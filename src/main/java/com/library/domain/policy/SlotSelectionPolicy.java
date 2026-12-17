package com.library.domain.policy;

import com.library.common.BusinessException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;

@Component
@Order(40)
public class SlotSelectionPolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        if (facts.getSlots() == null || facts.getSlots().isEmpty() || facts.getSlotCodes() == null
                || facts.getSlots().size() != new LinkedHashSet<String>(facts.getSlotCodes()).size()) {
            throw new BusinessException("请选择有效时段");
        }
    }
}
