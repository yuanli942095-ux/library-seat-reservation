package com.library.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.BusinessException;
import com.library.domain.ReservationStatus;
import com.library.domain.TimeSlotCode;
import com.library.entity.ReadingRoom;
import com.library.entity.Reservation;
import com.library.entity.ReservationSlot;
import com.library.entity.Seat;
import com.library.mapper.ReadingRoomMapper;
import com.library.mapper.ReservationMapper;
import com.library.mapper.ReservationSlotMapper;
import com.library.mapper.SeatMapper;
import com.library.security.AuthGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatMapper seatMapper;
    private final ReadingRoomMapper readingRoomMapper;
    private final ReservationMapper reservationMapper;
    private final ReservationSlotMapper reservationSlotMapper;

    public List<ReadingRoom> rooms() {
        AuthGuard.current();
        return readingRoomMapper.selectList(new LambdaQueryWrapper<ReadingRoom>().orderByAsc(ReadingRoom::getFloorNo));
    }

    public List<Map<String, Object>> search(Long roomId, LocalDate date, String seatType, Integer hasPower, List<String> focus) {
        AuthGuard.current();
        if (roomId == null || date == null) {
            throw new BusinessException("请选择阅览室和日期");
        }
        List<TimeSlotCode> slots = focus == null || focus.isEmpty() ? TimeSlotCode.all() : TimeSlotCode.parse(focus);
        LambdaQueryWrapper<Seat> wrapper = new LambdaQueryWrapper<Seat>().eq(Seat::getRoomId, roomId).orderByAsc(Seat::getId);
        if (StringUtils.hasText(seatType)) {
            wrapper.eq(Seat::getSeatType, seatType);
        }
        if (hasPower != null) {
            wrapper.eq(Seat::getHasPower, hasPower);
        }
        List<Map<String, Object>> views = new ArrayList<Map<String, Object>>();
        for (Seat seat : seatMapper.selectList(wrapper)) {
            Set<String> taken = takenCodes(seat.getId(), date);
            List<Map<String, Object>> slotViews = new ArrayList<Map<String, Object>>();
            for (TimeSlotCode slot : slots) {
                Map<String, Object> item = new HashMap<String, Object>();
                item.put("code", slot.getCode());
                item.put("label", slot.getLabel());
                item.put("free", "IDLE".equals(seat.getStatus()) && !taken.contains(slot.getCode()));
                slotViews.add(item);
            }
            Map<String, Object> view = new HashMap<String, Object>();
            view.put("id", seat.getId());
            view.put("seatNo", seat.getSeatNo());
            view.put("seatType", seat.getSeatType());
            view.put("hasPower", seat.getHasPower());
            view.put("status", seat.getStatus());
            view.put("slots", slotViews);
            views.add(view);
        }
        return views;
    }

    public void save(Seat seat) {
        AuthGuard.require("STAFF");
        if (seat.getRoomId() == null || !StringUtils.hasText(seat.getSeatNo())) {
            throw new BusinessException("座位信息不完整");
        }
        if (!StringUtils.hasText(seat.getSeatType())) {
            seat.setSeatType("普通");
        }
        if (seat.getHasPower() == null) {
            seat.setHasPower(0);
        }
        seat.setStatus("IDLE");
        seatMapper.insert(seat);
    }

    public void toggle(Long id) {
        AuthGuard.require("STAFF");
        Seat seat = seatMapper.selectById(id);
        if (seat == null) {
            throw new BusinessException("座位不存在");
        }
        seat.setStatus("IDLE".equals(seat.getStatus()) ? "DISABLED" : "IDLE");
        seatMapper.updateById(seat);
    }

    private Set<String> takenCodes(Long seatId, LocalDate date) {
        List<Reservation> rows = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getSeatId, seatId)
                .eq(Reservation::getReserveDate, date)
                .in(Reservation::getStatus, ReservationStatus.ACTIVE));
        Set<String> codes = new HashSet<String>();
        for (Reservation row : rows) {
            List<ReservationSlot> slots = reservationSlotMapper.selectList(new LambdaQueryWrapper<ReservationSlot>()
                    .eq(ReservationSlot::getReservationId, row.getId()));
            for (ReservationSlot slot : slots) {
                codes.add(slot.getSlotCode());
            }
        }
        return codes;
    }
}
