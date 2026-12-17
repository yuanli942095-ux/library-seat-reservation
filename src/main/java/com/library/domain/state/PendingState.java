package com.library.domain.state;

import com.library.common.BusinessException;
import com.library.domain.ReservationStatus;
import com.library.service.ViolationService;

import java.time.LocalDateTime;

public class PendingState extends AbstractReservationState {

    @Override
    public String code() {
        return ReservationStatus.PENDING;
    }

    @Override
    public void checkIn(ReservationMachine machine) {
        int early = machine.rule().getCheckInEarlyMin();
        int window = machine.rule().getCheckInWindowMin();
        LocalDateTime earliest = machine.deadline().minusMinutes(window + early);
        if (machine.now().isBefore(earliest)) {
            throw new BusinessException("最早可签到时刻 " + machine.text(earliest));
        }
        if (machine.now().isAfter(machine.deadline())) {
            machine.violate(ViolationService.NO_SHOW);
            throw new BusinessException("已超过签到时限，本次预约记违约");
        }
        machine.moveTo(ReservationStatus.IN_USE);
        machine.notify("CHECK_IN", "签到成功，暂离请在时限内返回");
    }

    @Override
    public void cancel(ReservationMachine machine) {
        if (machine.now().isAfter(machine.deadline())) {
            throw new BusinessException("已过签到截止时间，无法取消");
        }
        machine.moveTo(ReservationStatus.CANCELLED);
    }
}
