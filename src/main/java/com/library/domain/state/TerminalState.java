package com.library.domain.state;

/**
 * 已取消、已完成、已违约都不再接受读者操作，行为相同，只是状态码不同。
 */
public class TerminalState extends AbstractReservationState {

    private final String code;

    public TerminalState(String code) {
        this.code = code;
    }

    @Override
    public String code() {
        return code;
    }
}
