package com.lab.scenic.util;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** 请求参数校验工具：统一处理空值、超长、非法数字和非法日期 */
public final class ValidationUtil {

    private ValidationUtil() {
    }

    public static String str(HttpServletRequest req, String name, int maxLen, boolean required) {
        String value = req.getParameter(name);
        if (value == null) {
            value = "";
        }
        value = value.trim();
        if (value.isEmpty() && required) {
            throw new BizException("参数 [" + name + "] 不能为空");
        }
        if (value.length() > maxLen) {
            throw new BizException("参数 [" + name + "] 长度不能超过 " + maxLen);
        }
        return value;
    }

    public static int integer(HttpServletRequest req, String name, int min, int max) {
        String value = str(req, name, 11, true);
        try {
            int result = Integer.parseInt(value);
            if (result < min || result > max) {
                throw new BizException("参数 [" + name + "] 必须在 " + min + " 到 " + max + " 之间");
            }
            return result;
        } catch (NumberFormatException e) {
            throw new BizException("参数 [" + name + "] 必须是数字");
        }
    }

    public static LocalDate date(HttpServletRequest req, String name) {
        String value = str(req, name, 10, true);
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new BizException("参数 [" + name + "] 日期格式不正确，应为 yyyy-MM-dd");
        }
    }

    public static String phone(String phone) {
        if (!phone.matches("1[3-9]\\d{9}")) {
            throw new BizException("手机号格式不正确");
        }
        return phone;
    }
}
