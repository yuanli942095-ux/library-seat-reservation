package com.library.domain.state;

import com.library.common.BusinessException;

public abstract class AbstractReservationState implements ReservationState {

    @Override
    public void checkIn(ReservationMachine machine) {
        deny();
    }

    @Override
    public void cancel(ReservationMachine machine) {
        deny();
    }

    @Override
    public void leave(ReservationMachine machine) {
        deny();
    }

    @Override
    public void back(ReservationMachine machine) {
        deny();
    }

    @Override
    public void finish(ReservationMachine machine) {
        deny();
    }

    protected void deny() {
        throw new BusinessException("当前状态不允许该操作");
    }
}
