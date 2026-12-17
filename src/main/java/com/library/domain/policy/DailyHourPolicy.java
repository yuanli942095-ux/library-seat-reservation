package com.library.domain.policy;

import com.library.common.BusinessException;
import com.library.domain.TimeSlotCode;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(70)
public class DailyHourPolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        int askHours = facts.getSlots().size() * TimeSlotCode.HOURS;
        if (facts.getUsedHours() + askHours > facts.getRule().getMaxHoursPerDay()) {
            throw new BusinessException("每日上限 " + facts.getRule().getMaxHoursPerDay() + " 小时，当天已约 " + facts.getUsedHours() + " 小时");
        }
    }
}
