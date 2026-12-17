package com.library.common;

import lombok.Getter;

@Getter
public enum ResultEnum {

    SUCCESS("10000", "成功"),
    FAILED("10001", "失败"),
    TOKEN_NOT_EXISTS("20002", "TOKEN 不存在"),
    TOKEN_ERROR("20003", "TOKEN 解析错误"),
    TOKEN_TIMEOUT("20004", "TOKEN 过期失效，请重新登录"),
    PARAMS_VALIDATION_ERROR("20006", "参数校验异常"),
    BUSINESS_EXCEPTION("40000", "业务异常"),
    SYSTEM_ERROR("99999", "系统异常");

    private final String code;
    private final String message;

    ResultEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }
}
