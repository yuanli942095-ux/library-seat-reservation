package com.library.security;

import com.library.common.BusinessException;
import com.library.common.ResultEnum;

public final class AuthGuard {

    private AuthGuard() {
    }

    public static LoginUser current() {
        LoginUser user = UserContext.get();
        if (user == null) {
            throw new BusinessException(ResultEnum.TOKEN_NOT_EXISTS);
        }
        return user;
    }

    public static LoginUser require(String... roles) {
        LoginUser user = current();
        for (String role : roles) {
            if (role.equals(user.getRole())) {
                return user;
            }
        }
        throw new BusinessException("没有操作权限");
    }
}
