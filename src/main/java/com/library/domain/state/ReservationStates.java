package com.library.domain.state;

import com.library.common.BusinessException;
import com.library.domain.ReservationStatus;

import java.util.HashMap;
import java.util.Map;

public final class ReservationStates {

    private static final Map<String, ReservationState> STATES = new HashMap<String, ReservationState>();

    static {
        register(new PendingState());
        register(new InUseState());
        register(new TempLeaveState());
        register(new TerminalState(ReservationStatus.CANCELLED));
        register(new TerminalState(ReservationStatus.COMPLETED));
        register(new TerminalState(ReservationStatus.VIOLATED));
    }

    private ReservationStates() {
    }

    public static ReservationState of(String code) {
        ReservationState state = STATES.get(code);
        if (state == null) {
            throw new BusinessException("当前状态不允许该操作");
        }
        return state;
    }

    private static void register(ReservationState state) {
        STATES.put(state.code(), state);
    }
}
