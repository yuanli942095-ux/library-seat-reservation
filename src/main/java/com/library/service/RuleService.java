package com.library.service;

import com.library.common.BusinessException;
import com.library.entity.ReservationRule;
import com.library.mapper.ReservationRuleMapper;
import com.library.security.AuthGuard;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RuleService {

    private final ReservationRuleMapper reservationRuleMapper;

    public ReservationRule current() {
        ReservationRule rule = reservationRuleMapper.selectById(1L);
        if (rule == null) {
            throw new BusinessException("预约规则未初始化");
        }
        return rule;
    }

    public void update(ReservationRule incoming) {
        AuthGuard.require("STAFF");
        if (!legal(incoming)) {
            throw new BusinessException("规则参数不合法，修改未生效");
        }
        ReservationRule rule = current();
        rule.setMaxHoursPerDay(incoming.getMaxHoursPerDay());
        rule.setMaxAdvanceDays(incoming.getMaxAdvanceDays());
        rule.setCheckInEarlyMin(incoming.getCheckInEarlyMin());
        rule.setCheckInWindowMin(incoming.getCheckInWindowMin());
        rule.setTempLeaveLimitMin(incoming.getTempLeaveLimitMin());
        rule.setViolationPenalty(incoming.getViolationPenalty());
        rule.setMinCreditToReserve(incoming.getMinCreditToReserve());
        reservationRuleMapper.updateById(rule);
    }

    private boolean legal(ReservationRule rule) {
        return between(rule.getMaxHoursPerDay(), 2, 14)
                && between(rule.getMaxAdvanceDays(), 0, 14)
                && between(rule.getCheckInEarlyMin(), 0, 120)
                && between(rule.getCheckInWindowMin(), 1, 120)
                && between(rule.getTempLeaveLimitMin(), 1, 180)
                && between(rule.getViolationPenalty(), 1, 100)
                && between(rule.getMinCreditToReserve(), 0, 100);
    }

    private boolean between(Integer value, int min, int max) {
        return value != null && value >= min && value <= max;
    }
}
