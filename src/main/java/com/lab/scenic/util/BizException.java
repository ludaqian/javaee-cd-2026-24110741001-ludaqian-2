package com.lab.scenic.util;

/** 业务异常：controller 统一捕获后转换为 {code,message,data} 格式 */
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(400, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
