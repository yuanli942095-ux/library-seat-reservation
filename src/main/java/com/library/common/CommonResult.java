package com.library.common;

import lombok.Data;

@Data
public class CommonResult {

    private String code;
    private String message;
    private Object data;

    public static CommonResult markSuccess(Object data) {
        CommonResult result = new CommonResult();
        result.setCode(ResultEnum.SUCCESS.getCode());
        result.setMessage(ResultEnum.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    public static CommonResult markSuccess() {
        CommonResult result = new CommonResult();
        result.setCode(ResultEnum.SUCCESS.getCode());
        result.setMessage(ResultEnum.SUCCESS.getMessage());
        return result;
    }

    public static CommonResult markFailed(String code, String message) {
        CommonResult result = new CommonResult();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
