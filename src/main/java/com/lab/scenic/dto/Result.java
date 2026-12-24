package com.lab.scenic.dto;

import com.lab.scenic.util.JsonUtil;

/** 全局统一返回格式：{code: 200/4xx/500, message: 中文提示, data: 数据} */
public class Result {

    private final int code;
    private final String message;
    private final Object data;

    public Result(int code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static Result ok(Object data) {
        return new Result(200, "操作成功", data);
    }

    public static Result ok() {
        return ok(null);
    }

    public static Result fail(int code, String message) {
        return new Result(code, message, null);
    }

    public static Result fail(String message) {
        return fail(400, message);
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public Object getData() {
        return data;
    }

    public String toJson() {
        return JsonUtil.toJson(this);
    }
}
