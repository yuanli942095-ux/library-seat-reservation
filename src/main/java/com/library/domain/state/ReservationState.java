package com.library.domain.state;

/**
 * 预约生命周期的一个状态。每个状态自己决定哪些操作合法、迁到哪里。
 */
public interface ReservationState {

    String code();

    void checkIn(ReservationMachine machine);

    void cancel(ReservationMachine machine);

    void leave(ReservationMachine machine);

    void back(ReservationMachine machine);

    void finish(ReservationMachine machine);
}
