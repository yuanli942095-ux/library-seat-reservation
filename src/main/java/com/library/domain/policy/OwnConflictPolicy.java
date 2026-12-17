package com.library.domain.policy;

import com.library.common.BusinessException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(80)
public class OwnConflictPolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        if (facts.getOwnConflict() != null && !facts.getOwnConflict().isEmpty()) {
            throw new BusinessException("你在该时段已有预约，请先取消：" + facts.join(facts.getOwnConflict()));
        }
    }
}
