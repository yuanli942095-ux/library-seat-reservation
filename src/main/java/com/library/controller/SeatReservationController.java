package com.library.controller;

import com.library.common.CommonResult;
import com.library.dto.ReserveRequest;
import com.library.entity.ReservationRule;
import com.library.entity.Seat;
import com.library.security.AuthGuard;
import com.library.service.ReservationService;
import com.library.service.RuleService;
import com.library.service.SeatService;
import com.library.service.ViolationService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class SeatReservationController {

    private final SeatService seatService;
    private final ReservationService reservationService;
    private final RuleService ruleService;
    private final ViolationService violationService;

    @GetMapping("/api/rooms")
    public CommonResult rooms() {
        return CommonResult.markSuccess(seatService.rooms());
    }

    @GetMapping("/api/seats")
    public CommonResult seats(@RequestParam("roomId") Long roomId,
                              @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                              @RequestParam(value = "seatType", required = false) String seatType,
                              @RequestParam(value = "hasPower", required = false) Integer hasPower,
                              @RequestParam(value = "slots", required = false) String slots) {
        List<String> focus = slots == null || slots.trim().isEmpty() ? null : Arrays.asList(slots.split(","));
        return CommonResult.markSuccess(seatService.search(roomId, date, seatType, hasPower, focus));
    }

    @PostMapping("/api/seats")
    public CommonResult saveSeat(@RequestBody Seat seat) {
        seatService.save(seat);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/seats/{id}/toggle")
    public CommonResult toggle(@PathVariable("id") Long id) {
        seatService.toggle(id);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/reservations")
    public CommonResult reserve(@RequestBody ReserveRequest request) {
        return CommonResult.markSuccess(reservationService.reserve(request.getSeatId(), request.getReserveDate(), request.getSlotCodes()));
    }

    @GetMapping("/api/reservations/mine")
    public CommonResult mine() {
        return CommonResult.markSuccess(reservationService.mine());
    }

    @GetMapping("/api/reservations/today")
    public CommonResult today() {
        return CommonResult.markSuccess(reservationService.today());
    }

    @PostMapping("/api/reservations/{id}/check-in")
    public CommonResult checkIn(@PathVariable("id") Long id) {
        reservationService.checkIn(id);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/reservations/{id}/cancel")
    public CommonResult cancel(@PathVariable("id") Long id) {
        reservationService.cancel(id);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/reservations/{id}/leave")
    public CommonResult leave(@PathVariable("id") Long id) {
        reservationService.leave(id);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/reservations/{id}/back")
    public CommonResult back(@PathVariable("id") Long id) {
        reservationService.back(id);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/reservations/{id}/finish")
    public CommonResult finish(@PathVariable("id") Long id) {
        reservationService.finish(id);
        return CommonResult.markSuccess();
    }

    @GetMapping("/api/rules")
    public CommonResult rule() {
        AuthGuard.current();
        return CommonResult.markSuccess(ruleService.current());
    }

    @PostMapping("/api/rules")
    public CommonResult updateRule(@RequestBody ReservationRule rule) {
        ruleService.update(rule);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/reservations/{id}/violate")
    public CommonResult manualViolate(@PathVariable("id") Long id) {
        violationService.manual(id);
        return CommonResult.markSuccess();
    }

    @PostMapping("/api/patrol/run")
    public CommonResult patrol() {
        AuthGuard.require("STAFF");
        return CommonResult.markSuccess(violationService.scan());
    }

    @PostMapping("/api/violations/{id}/appeal")
    public CommonResult appeal(@PathVariable("id") Long id) {
        violationService.appeal(id, AuthGuard.require("READER").getUserId());
        return CommonResult.markSuccess();
    }
}
