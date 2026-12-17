package com.library.domain.state;

import com.library.domain.ReservationStatus;

public class InUseState extends AbstractReservationState {

    @Override
    public String code() {
        return ReservationStatus.IN_USE;
    }

    @Override
    public void leave(ReservationMachine machine) {
        machine.reservation().setLeaveTime(machine.now());
        machine.moveTo(ReservationStatus.TEMP_LEAVE);
    }

    @Override
    public void finish(ReservationMachine machine) {
        machine.moveTo(ReservationStatus.COMPLETED);
    }
}
