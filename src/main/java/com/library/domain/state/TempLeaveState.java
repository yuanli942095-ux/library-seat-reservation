package com.library.domain.state;

import com.library.common.BusinessException;
import com.library.domain.ReservationStatus;
import com.library.service.ViolationService;

import java.time.LocalDateTime;

public class TempLeaveState extends AbstractReservationState {

    @Override
    public String code() {
        return ReservationStatus.TEMP_LEAVE;
    }

    @Override
    public void back(ReservationMachine machine) {
        LocalDateTime deadline = machine.reservation().getLeaveTime().plusMinutes(machine.rule().getTempLeaveLimitMin());
        if (deadline.isBefore(machine.now())) {
            machine.violate(ViolationService.TEMP_LEAVE);
            throw new BusinessException("暂离已超时，本次预约记违约");
        }
        machine.reservation().setLeaveTime(null);
        machine.moveTo(ReservationStatus.IN_USE);
    }

    @Override
    public void finish(ReservationMachine machine) {
        machine.moveTo(ReservationStatus.COMPLETED);
    }
}
