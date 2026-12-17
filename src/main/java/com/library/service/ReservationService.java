package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.BusinessException;
import com.library.domain.ReservationStatus;
import com.library.domain.TimeSlotCode;
import com.library.domain.policy.ReserveFacts;
import com.library.domain.policy.ReservePolicy;
import com.library.domain.state.ReservationMachine;
import com.library.entity.ReadingRoom;
import com.library.entity.Reservation;
import com.library.entity.ReservationSlot;
import com.library.entity.Seat;
import com.library.entity.SysUser;
import com.library.mapper.ReadingRoomMapper;
import com.library.mapper.ReservationMapper;
import com.library.mapper.ReservationSlotMapper;
import com.library.mapper.SeatMapper;
import com.library.mapper.SysUserMapper;
import com.library.security.AuthGuard;
import com.library.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final ReservationSlotMapper reservationSlotMapper;
    private final SeatMapper seatMapper;
    private final ReadingRoomMapper readingRoomMapper;
    private final SysUserMapper sysUserMapper;
    private final RuleService ruleService;
    private final NoticeService noticeService;
    private final ViolationService violationService;
    private final List<ReservePolicy> reservePolicies;
    private final Clock clock;

    @Transactional
    public Map<String, Object> reserve(Long seatId, LocalDate date, List<String> slotCodes) {
        LoginUser login = AuthGuard.require("READER");
        LocalDateTime now = LocalDateTime.now(clock);
        SysUser reader = sysUserMapper.selectById(login.getUserId());
        List<TimeSlotCode> slots = TimeSlotCode.parse(slotCodes);
        Seat seat = seatMapper.selectById(seatId);
        ReserveFacts facts = new ReserveFacts();
        facts.setReader(reader);
        facts.setRule(ruleService.current());
        facts.setNow(now);
        facts.setDate(date);
        facts.setSlotCodes(slotCodes);
        facts.setSlots(slots);
        facts.setSeat(seat);
        facts.setUsedHours(reader == null ? 0 : activeHours(reader.getId(), date));
        facts.setOwnConflict(reader == null ? new ArrayList<String>() : conflicts(reader.getId(), null, date, slots));
        facts.setSeatConflict(seat == null ? new ArrayList<String>() : conflicts(null, seat.getId(), date, slots));
        List<ReservePolicy> ordered = new ArrayList<ReservePolicy>(reservePolicies);
        AnnotationAwareOrderComparator.sort(ordered);
        for (ReservePolicy policy : ordered) {
            policy.check(facts);
        }
        LocalDateTime deadline = date.atTime(slots.get(0).getStart()).plusMinutes(facts.getRule().getCheckInWindowMin());
        Reservation reservation = new Reservation();
        reservation.setUserId(reader.getId());
        reservation.setSeatId(seat.getId());
        reservation.setReserveDate(date);
        reservation.setStatus(ReservationStatus.PENDING);
        reservation.setCheckInDeadline(deadline);
        reservation.setCreateTime(now);
        reservationMapper.insert(reservation);
        for (TimeSlotCode slot : slots) {
            ReservationSlot row = new ReservationSlot();
            row.setReservationId(reservation.getId());
            row.setSlotCode(slot.getCode());
            reservationSlotMapper.insert(row);
        }
        noticeService.push(reader.getId(), "RESERVE",
                "已预约 " + seat.getSeatNo() + "，签到截止 " + deadline.toString().replace('T', ' '), now);
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("id", reservation.getId());
        result.put("checkInDeadline", deadline);
        return result;
    }

    @Transactional
    public void checkIn(Long id) {
        machine(own(id)).checkIn();
    }

    @Transactional
    public void cancel(Long id) {
        machine(own(id)).cancel();
    }

    @Transactional
    public void leave(Long id) {
        machine(own(id)).leave();
    }

    @Transactional
    public void back(Long id) {
        machine(own(id)).back();
    }

    @Transactional
    public void finish(Long id) {
        machine(own(id)).finish();
    }

    public List<Map<String, Object>> mine() {
        LoginUser login = AuthGuard.require("READER");
        return toView(reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, login.getUserId())
                .orderByDesc(Reservation::getId)));
    }

    public List<Map<String, Object>> today() {
        AuthGuard.require("STAFF");
        return toView(reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getReserveDate, LocalDate.now(clock))
                .orderByAsc(Reservation::getId)));
    }

    private int activeHours(Long userId, LocalDate date) {
        List<Reservation> rows = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .eq(Reservation::getReserveDate, date)
                .in(Reservation::getStatus, ReservationStatus.ACTIVE));
        int count = 0;
        for (Reservation row : rows) {
            count += codes(row.getId()).size();
        }
        return count * TimeSlotCode.HOURS;
    }

    private List<String> conflicts(Long userId, Long seatId, LocalDate date, List<TimeSlotCode> slots) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getReserveDate, date)
                .in(Reservation::getStatus, ReservationStatus.ACTIVE);
        if (userId != null) {
            wrapper.eq(Reservation::getUserId, userId);
        }
        if (seatId != null) {
            wrapper.eq(Reservation::getSeatId, seatId);
        }
        List<String> hit = new ArrayList<String>();
        for (Reservation row : reservationMapper.selectList(wrapper)) {
            List<String> owned = codes(row.getId());
            for (TimeSlotCode slot : slots) {
                if (owned.contains(slot.getCode()) && !hit.contains(slot.getLabel())) {
                    hit.add(slot.getLabel());
                }
            }
        }
        return hit;
    }

    private List<String> codes(Long reservationId) {
        List<ReservationSlot> rows = reservationSlotMapper.selectList(new LambdaQueryWrapper<ReservationSlot>()
                .eq(ReservationSlot::getReservationId, reservationId));
        List<String> codes = new ArrayList<String>();
        for (ReservationSlot row : rows) {
            codes.add(row.getSlotCode());
        }
        return codes;
    }

    private Reservation own(Long id) {
        LoginUser login = AuthGuard.require("READER");
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null || !login.getUserId().equals(reservation.getUserId())) {
            throw new BusinessException("无权操作他人的预约");
        }
        return reservation;
    }

    private ReservationMachine machine(Reservation reservation) {
        return new ReservationMachine(reservation, ruleService.current(), LocalDateTime.now(clock),
                violationService, reservationMapper, noticeService);
    }

    private List<Map<String, Object>> toView(List<Reservation> rows) {
        List<Map<String, Object>> views = new ArrayList<Map<String, Object>>();
        for (Reservation row : rows) {
            Seat seat = seatMapper.selectById(row.getSeatId());
            ReadingRoom room = seat == null ? null : readingRoomMapper.selectById(seat.getRoomId());
            SysUser user = sysUserMapper.selectById(row.getUserId());
            List<String> labels = new ArrayList<String>();
            for (String code : codes(row.getId())) {
                TimeSlotCode slot = TimeSlotCode.of(code);
                if (slot != null) {
                    labels.add(slot.getLabel());
                }
            }
            Map<String, Object> view = new HashMap<String, Object>();
            view.put("id", row.getId());
            view.put("status", row.getStatus());
            view.put("statusLabel", ReservationStatus.label(row.getStatus()));
            view.put("reserveDate", row.getReserveDate());
            view.put("seatNo", seat == null ? "" : seat.getSeatNo());
            view.put("roomName", room == null ? "" : room.getName());
            view.put("realName", user == null ? "" : user.getRealName());
            view.put("slots", labels);
            view.put("checkInDeadline", row.getCheckInDeadline());
            views.add(view);
        }
        return views;
    }
}
