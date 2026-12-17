package com.library.domain.policy;

import com.library.common.BusinessException;
import com.library.domain.TimeSlotCode;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(50)
public class StartedSlotPolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        List<String> started = new ArrayList<String>();
        for (TimeSlotCode slot : facts.getSlots()) {
            if (facts.getDate().equals(facts.getNow().toLocalDate()) && !slot.getStart().isAfter(facts.getNow().toLocalTime())) {
                started.add(slot.getLabel());
            }
        }
        if (!started.isEmpty()) {
            throw new BusinessException("时段已开始：" + facts.join(started));
        }
    }
}
