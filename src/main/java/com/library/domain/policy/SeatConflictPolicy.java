package com.library.domain.policy;

import com.library.common.BusinessException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(90)
public class SeatConflictPolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        if (facts.getSeatConflict() != null && !facts.getSeatConflict().isEmpty()) {
            throw new BusinessException("该座位在所选时段已被预约：" + facts.join(facts.getSeatConflict()));
        }
    }
}
