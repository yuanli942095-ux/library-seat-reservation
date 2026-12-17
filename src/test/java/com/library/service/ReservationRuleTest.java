package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.BusinessException;
import com.library.domain.MutableClock;
import com.library.domain.ReservationStatus;
import com.library.entity.Reservation;
import com.library.entity.ReservationRule;
import com.library.entity.SysUser;
import com.library.entity.ViolationRecord;
import com.library.mapper.ReservationMapper;
import com.library.mapper.SysUserMapper;
import com.library.mapper.ViolationRecordMapper;
import com.library.security.LoginUser;
import com.library.security.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ReservationRuleTest {

    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ViolationService violationService;
    @Autowired
    private RuleService ruleService;
    @Autowired
    private SeatService seatService;
    @Autowired
    private AuthService authService;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private ReservationMapper reservationMapper;
    @Autowired
    private ViolationRecordMapper violationRecordMapper;
    @Autowired
    private MutableClock clock;

    private SysUser reader;

    @BeforeEach
    void setUp() {
        clock.set(LocalDateTime.of(2026, 12, 15, 7, 0));
        reader = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "2023001"));
        login(reader.getId(), "READER");
    }

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    void reserveTwoSlots() {
        reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10", "12"));
        assertEquals(1, reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>().eq(Reservation::getUserId, reader.getId())));
    }

    @Test
    void conflictReturnsEverySlot() {
        reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10", "12"));
        SysUser other = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "2023002"));
        login(other.getId(), "READER");
        BusinessException ex = assertThrows(BusinessException.class, () ->
                reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10", "12")));
        assertTrue(ex.getMessage().contains("10:00-12:00"));
        assertTrue(ex.getMessage().contains("12:00-14:00"));
    }

    @Test
    void dailyLimitRejectsEightHours() {
        BusinessException ex = assertThrows(BusinessException.class, () ->
                reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("08", "10", "12", "14")));
        assertTrue(ex.getMessage().contains("每日上限"));
        assertEquals(0, reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>().eq(Reservation::getUserId, reader.getId())));
    }

    @Test
    void checkInTooEarly() {
        reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10"));
        Long id = latestId();
        clock.set(LocalDateTime.of(2026, 12, 15, 9, 44));
        BusinessException ex = assertThrows(BusinessException.class, () -> reservationService.checkIn(id));
        assertTrue(ex.getMessage().contains("最早可签到"));
    }

    @Test
    void checkInThenLateCheckInViolatesOnce() {
        reservationService.reserve(2L, LocalDate.of(2026, 12, 15), Arrays.asList("10"));
        Long id = latestId();
        clock.set(LocalDateTime.of(2026, 12, 15, 10, 31));
        BusinessException ex = assertThrows(BusinessException.class, () -> reservationService.checkIn(id));
        assertTrue(ex.getMessage().contains("记违约"));
        assertEquals(ReservationStatus.VIOLATED, reservationMapper.selectById(id).getStatus());
        assertEquals(Integer.valueOf(90), sysUserMapper.selectById(reader.getId()).getCreditScore());
        violationService.violate(id, ViolationService.NO_SHOW);
        assertEquals(Integer.valueOf(90), sysUserMapper.selectById(reader.getId()).getCreditScore());
        assertEquals(1, violationRecordMapper.selectCount(null));
    }

    @Test
    void otherReaderCannotCancel() {
        reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10"));
        Long id = latestId();
        SysUser other = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "2023002"));
        login(other.getId(), "READER");
        BusinessException ex = assertThrows(BusinessException.class, () -> reservationService.cancel(id));
        assertTrue(ex.getMessage().contains("无权操作"));
    }

    @Test
    void wrongPassword() {
        BusinessException ex = assertThrows(BusinessException.class, () -> authService.login("2023001", "bad"));
        assertTrue(ex.getMessage().contains("账号或密码"));
    }

    @Test
    void checkInThenFinish() {
        Long id = reserveAt("10");
        clock.set(LocalDateTime.of(2026, 12, 15, 9, 50));
        reservationService.checkIn(id);
        reservationService.finish(id);
        assertEquals(ReservationStatus.COMPLETED, reservationMapper.selectById(id).getStatus());
    }

    @Test
    void pendingCannotLeave() {
        Long id = reserveAt("10");
        BusinessException ex = assertThrows(BusinessException.class, () -> reservationService.leave(id));
        assertTrue(ex.getMessage().contains("当前状态不允许"));
        assertEquals(ReservationStatus.PENDING, reservationMapper.selectById(id).getStatus());
    }

    @Test
    void cancelAfterDeadlineStaysPending() {
        Long id = reserveAt("10");
        clock.set(LocalDateTime.of(2026, 12, 15, 10, 31));
        BusinessException ex = assertThrows(BusinessException.class, () -> reservationService.cancel(id));
        assertTrue(ex.getMessage().contains("无法取消"));
        assertEquals(ReservationStatus.PENDING, reservationMapper.selectById(id).getStatus());
    }

    @Test
    void tempLeaveReturnsInsideLimit() {
        Long id = reserveAt("10");
        clock.set(LocalDateTime.of(2026, 12, 15, 9, 50));
        reservationService.checkIn(id);
        clock.set(LocalDateTime.of(2026, 12, 15, 10, 5));
        reservationService.leave(id);
        clock.set(LocalDateTime.of(2026, 12, 15, 10, 20));
        reservationService.back(id);
        Reservation reservation = reservationMapper.selectById(id);
        assertEquals(ReservationStatus.IN_USE, reservation.getStatus());
        assertEquals(null, reservation.getLeaveTime());
    }

    @Test
    void tempLeaveTimeoutViolatesOnce() {
        Long id = reserveAt("10");
        clock.set(LocalDateTime.of(2026, 12, 15, 9, 50));
        reservationService.checkIn(id);
        clock.set(LocalDateTime.of(2026, 12, 15, 10, 5));
        reservationService.leave(id);
        clock.set(LocalDateTime.of(2026, 12, 15, 10, 36));
        BusinessException ex = assertThrows(BusinessException.class, () -> reservationService.back(id));
        assertTrue(ex.getMessage().contains("暂离已超时"));
        assertEquals(ReservationStatus.VIOLATED, reservationMapper.selectById(id).getStatus());
        assertEquals(Integer.valueOf(90), sysUserMapper.selectById(reader.getId()).getCreditScore());
        assertEquals(false, violationService.violate(id, ViolationService.TEMP_LEAVE));
        assertEquals(Integer.valueOf(90), sysUserMapper.selectById(reader.getId()).getCreditScore());
    }

    @Test
    void lowCreditCannotReserve() {
        reader.setCreditScore(59);
        sysUserMapper.updateById(reader);
        BusinessException ex = assertThrows(BusinessException.class, () ->
                reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10")));
        assertTrue(ex.getMessage().contains("信用分"));
    }

    @Test
    void disabledAccountCannotReserve() {
        reader.setStatus(0);
        sysUserMapper.updateById(reader);
        BusinessException ex = assertThrows(BusinessException.class, () ->
                reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10")));
        assertTrue(ex.getMessage().contains("账号已停用"));
    }

    @Test
    void disabledSeatCannotReserve() {
        login(staff().getId(), "STAFF");
        seatService.toggle(1L);
        login(reader.getId(), "READER");
        BusinessException ex = assertThrows(BusinessException.class, () ->
                reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10")));
        assertTrue(ex.getMessage().contains("座位不可预约"));
    }

    @Test
    void dailyLimitBeatsConflict() {
        reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10", "12"));
        BusinessException ex = assertThrows(BusinessException.class, () ->
                reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList("10", "12", "14")));
        assertTrue(ex.getMessage().contains("每日上限"));
        assertEquals(1, reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>().eq(Reservation::getUserId, reader.getId())));
    }

    @Test
    void illegalRuleLeavesCurrentUntouched() {
        login(staff().getId(), "STAFF");
        ReservationRule current = ruleService.current();
        ReservationRule incoming = new ReservationRule();
        incoming.setMaxHoursPerDay(current.getMaxHoursPerDay());
        incoming.setMaxAdvanceDays(current.getMaxAdvanceDays());
        incoming.setCheckInEarlyMin(current.getCheckInEarlyMin());
        incoming.setCheckInWindowMin(0);
        incoming.setTempLeaveLimitMin(current.getTempLeaveLimitMin());
        incoming.setViolationPenalty(current.getViolationPenalty());
        incoming.setMinCreditToReserve(current.getMinCreditToReserve());
        BusinessException ex = assertThrows(BusinessException.class, () -> ruleService.update(incoming));
        assertTrue(ex.getMessage().contains("规则参数不合法"));
        assertEquals(Integer.valueOf(30), ruleService.current().getCheckInWindowMin());
    }

    @Test
    void staffManualViolateOnce() {
        Long id = reserveAt("14");
        login(staff().getId(), "STAFF");
        violationService.manual(id);
        assertEquals(ReservationStatus.VIOLATED, reservationMapper.selectById(id).getStatus());
        assertEquals(Integer.valueOf(90), sysUserMapper.selectById(reader.getId()).getCreditScore());
        ViolationRecord record = violationRecordMapper.selectOne(new LambdaQueryWrapper<ViolationRecord>().last("limit 1"));
        assertEquals(ViolationService.MANUAL, record.getViolationType());
        BusinessException ex = assertThrows(BusinessException.class, () -> violationService.manual(id));
        assertTrue(ex.getMessage().contains("不能记违约"));
        assertEquals(Integer.valueOf(90), sysUserMapper.selectById(reader.getId()).getCreditScore());
    }

    private Long reserveAt(String slot) {
        reservationService.reserve(1L, LocalDate.of(2026, 12, 15), Arrays.asList(slot));
        return latestId();
    }

    private SysUser staff() {
        return sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin"));
    }

    private Long latestId() {
        return reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, reader.getId())
                .orderByDesc(Reservation::getId)
                .last("limit 1")).getId();
    }

    private void login(Long userId, String role) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(userId);
        loginUser.setRole(role);
        UserContext.set(loginUser);
    }
}
