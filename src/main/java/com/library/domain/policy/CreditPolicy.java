package com.library.domain.policy;

import com.library.common.BusinessException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(20)
public class CreditPolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        int credit = facts.getReader().getCreditScore() == null ? 0 : facts.getReader().getCreditScore();
        if (credit < facts.getRule().getMinCreditToReserve()) {
            throw new BusinessException("信用分 " + credit + "，预约需要不低于 " + facts.getRule().getMinCreditToReserve());
        }
    }
}
