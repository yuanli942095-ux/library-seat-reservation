package com.library.domain.policy;

import com.library.common.BusinessException;
import com.library.entity.Seat;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(60)
public class SeatIdlePolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        Seat seat = facts.getSeat();
        if (seat == null || !"IDLE".equals(seat.getStatus())) {
            throw new BusinessException("座位不可预约");
        }
    }
}
