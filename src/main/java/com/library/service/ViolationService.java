package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.BusinessException;
import com.library.domain.ReservationStatus;
import com.library.entity.Reservation;
import com.library.entity.ReservationRule;
import com.library.entity.SysUser;
import com.library.entity.ViolationRecord;
import com.library.mapper.ReservationMapper;
import com.library.mapper.SysUserMapper;
import com.library.mapper.ViolationRecordMapper;
import com.library.security.AuthGuard;
import com.library.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 违约判定独立成服务：签到超时和定时扫描共用同一处，已终态直接返回，保证不重复扣分。
 */
@Service
@RequiredArgsConstructor
public class ViolationService {

    public static final String NO_SHOW = "NO_SHOW";
    public static final String TEMP_LEAVE = "TEMP_LEAVE";
    public static final String MANUAL = "MANUAL";

    private final ReservationMapper reservationMapper;
    private final SysUserMapper sysUserMapper;
    private final ViolationRecordMapper violationRecordMapper;
    private final RuleService ruleService;
    private final NoticeService noticeService;
    private final Clock clock;

    @Transactional
    public boolean violate(Long reservationId, String type) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null || !ReservationStatus.isActive(reservation.getStatus())) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now(clock);
        ReservationRule rule = ruleService.current();
        reservation.setStatus(ReservationStatus.VIOLATED);
        reservation.setUpdateTime(now);
        reservationMapper.updateById(reservation);

        SysUser user = sysUserMapper.selectById(reservation.getUserId());
        int score = user.getCreditScore() == null ? 0 : user.getCreditScore();
        score = Math.max(0, score - rule.getViolationPenalty());
        user.setCreditScore(score);
        if (score <= 0) {
            user.setStatus(0);
        }
        sysUserMapper.updateById(user);

        ViolationRecord record = new ViolationRecord();
        record.setUserId(user.getId());
        record.setReservationId(reservationId);
        record.setViolationType(type);
        record.setCreditAfter(score);
        record.setAppealed(0);
        record.setCreateTime(now);
        violationRecordMapper.insert(record);
        noticeService.push(user.getId(), "VIOLATION",
                "预约已记违约，扣除 " + rule.getViolationPenalty() + " 分，当前信用分 " + score, now);
        return true;
    }

    @Transactional
    public int scan() {
        LocalDateTime now = LocalDateTime.now(clock);
        ReservationRule rule = ruleService.current();
        int hits = 0;
        List<Reservation> pending = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, ReservationStatus.PENDING)
                .lt(Reservation::getCheckInDeadline, now));
        for (Reservation reservation : pending) {
            if (violate(reservation.getId(), NO_SHOW)) {
                hits++;
            }
        }
        List<Reservation> away = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, ReservationStatus.TEMP_LEAVE)
                .isNotNull(Reservation::getLeaveTime)
                .lt(Reservation::getLeaveTime, now.minusMinutes(rule.getTempLeaveLimitMin())));
        for (Reservation reservation : away) {
            if (violate(reservation.getId(), TEMP_LEAVE)) {
                hits++;
            }
        }
        return hits;
    }

    @Transactional
    public void manual(Long reservationId) {
        AuthGuard.require("STAFF");
        if (!violate(reservationId, MANUAL)) {
            throw new BusinessException("当前预约不能记违约");
        }
    }

    public List<Map<String, Object>> list() {
        LoginUser user = AuthGuard.current();
        LambdaQueryWrapper<ViolationRecord> wrapper = new LambdaQueryWrapper<ViolationRecord>()
                .orderByDesc(ViolationRecord::getId);
        if ("READER".equals(user.getRole())) {
            wrapper.eq(ViolationRecord::getUserId, user.getUserId());
        }
        List<Map<String, Object>> views = new ArrayList<Map<String, Object>>();
        for (ViolationRecord record : violationRecordMapper.selectList(wrapper)) {
            SysUser owner = sysUserMapper.selectById(record.getUserId());
            Map<String, Object> view = new HashMap<String, Object>();
            view.put("id", record.getId());
            view.put("userId", record.getUserId());
            view.put("realName", owner == null ? "" : owner.getRealName());
            view.put("reservationId", record.getReservationId());
            view.put("violationType", record.getViolationType());
            view.put("typeLabel", typeLabel(record.getViolationType()));
            view.put("creditAfter", record.getCreditAfter());
            view.put("appealed", record.getAppealed());
            view.put("createTime", record.getCreateTime());
            views.add(view);
        }
        return views;
    }

    public void appeal(Long id, Long userId) {
        ViolationRecord record = violationRecordMapper.selectById(id);
        if (record == null || !userId.equals(record.getUserId())) {
            throw new BusinessException("违约记录不存在");
        }
        record.setAppealed(1);
        violationRecordMapper.updateById(record);
    }

    private String typeLabel(String type) {
        if (NO_SHOW.equals(type)) {
            return "未签到";
        }
        if (TEMP_LEAVE.equals(type)) {
            return "暂离超时";
        }
        if (MANUAL.equals(type)) {
            return "馆员登记";
        }
        return type;
    }
}
