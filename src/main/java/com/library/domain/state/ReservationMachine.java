package com.library.domain.state;

import com.library.entity.Reservation;
import com.library.entity.ReservationRule;
import com.library.mapper.ReservationMapper;
import com.library.service.NoticeService;
import com.library.service.ViolationService;

import java.time.LocalDateTime;

/**
 * 一次状态迁移用到的预约单和协作对象。状态类只通过它改数据和发通知。
 */
public class ReservationMachine {

    private final Reservation reservation;
    private final ReservationRule rule;
    private final LocalDateTime now;
    private final ViolationService violationService;
    private final ReservationMapper reservationMapper;
    private final NoticeService noticeService;

    public ReservationMachine(Reservation reservation, ReservationRule rule, LocalDateTime now,
                              ViolationService violationService, ReservationMapper reservationMapper,
                              NoticeService noticeService) {
        this.reservation = reservation;
        this.rule = rule;
        this.now = now;
        this.violationService = violationService;
        this.reservationMapper = reservationMapper;
        this.noticeService = noticeService;
    }

    public void checkIn() {
        ReservationStates.of(reservation.getStatus()).checkIn(this);
    }

    public void cancel() {
        ReservationStates.of(reservation.getStatus()).cancel(this);
    }

    public void leave() {
        ReservationStates.of(reservation.getStatus()).leave(this);
    }

    public void back() {
        ReservationStates.of(reservation.getStatus()).back(this);
    }

    public void finish() {
        ReservationStates.of(reservation.getStatus()).finish(this);
    }

    public Reservation reservation() {
        return reservation;
    }

    public ReservationRule rule() {
        return rule;
    }

    public LocalDateTime now() {
        return now;
    }

    public LocalDateTime deadline() {
        return reservation.getCheckInDeadline();
    }

    public void moveTo(String status) {
        reservation.setStatus(status);
        reservation.setUpdateTime(now);
        reservationMapper.updateById(reservation);
    }

    public void violate(String type) {
        violationService.violate(reservation.getId(), type);
    }

    public void notify(String type, String content) {
        noticeService.push(reservation.getUserId(), type, content, now);
    }

    public String text(LocalDateTime time) {
        return time.toString().replace('T', ' ');
    }
}
