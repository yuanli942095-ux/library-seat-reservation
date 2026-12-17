package com.library.domain.policy;

import com.library.common.BusinessException;
import com.library.entity.SysUser;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(10)
public class AccountEnabledPolicy implements ReservePolicy {

    @Override
    public void check(ReserveFacts facts) {
        SysUser reader = facts.getReader();
        if (reader == null || (reader.getStatus() != null && reader.getStatus() == 0)) {
            throw new BusinessException("账号已停用");
        }
    }
}
