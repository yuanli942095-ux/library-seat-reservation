package com.library.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public CommonResult handleBusiness(BusinessException ex) {
        return CommonResult.markFailed(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public CommonResult handleValid(Exception ex) {
        return CommonResult.markFailed(ResultEnum.PARAMS_VALIDATION_ERROR.getCode(),
                ResultEnum.PARAMS_VALIDATION_ERROR.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public CommonResult handleAny(Exception ex) {
        log.error("系统异常", ex);
        return CommonResult.markFailed(ResultEnum.SYSTEM_ERROR.getCode(), ResultEnum.SYSTEM_ERROR.getMessage());
    }
}
