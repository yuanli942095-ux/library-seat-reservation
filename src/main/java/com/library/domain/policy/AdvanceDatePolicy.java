package com.library.domain.policy;

import com.library.common.BusinessException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@Order(30)
public class AdvanceDatePolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        LocalDate today = facts.getNow().toLocalDate();
        LocalDate date = facts.getDate();
        int days = facts.getRule().getMaxAdvanceDays();
        if (date == null || date.isBefore(today) || date.isAfter(today.plusDays(days))) {
            throw new BusinessException("只能预约今天起 " + days + " 天内的座位");
        }
    }
}
