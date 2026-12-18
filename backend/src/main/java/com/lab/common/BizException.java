package com.lab.common;

/** 业务异常：Service 层抛出，由 GlobalExceptionHandler 统一转成 JSON */
public class BizException extends RuntimeException {
    private final int code;

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
