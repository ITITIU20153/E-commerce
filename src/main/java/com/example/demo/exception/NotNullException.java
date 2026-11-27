package com.example.demo.exception;

import com.example.demo.enums.ErrorCodeEnum;


public class NotNullException extends RuntimeException{
    private  ErrorCodeEnum errorCodeEnum;
    public NotNullException(ErrorCodeEnum errorCodeEnum) {
        super(errorCodeEnum.getMessage());
        this.errorCodeEnum = errorCodeEnum;
    }
    public ErrorCodeEnum getErrorCodeEnum() {
        return errorCodeEnum;
    }
}
