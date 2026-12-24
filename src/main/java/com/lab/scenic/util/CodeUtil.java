package com.lab.scenic.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 预约编号与核销码生成工具。
 * 编号包含时间前缀便于人工识别，尾部使用 UUID 去横线后的随机片段保证全局唯一；
 * 数据库唯一索引作为最后一道防线。
 */
public final class CodeUtil {

    private static final DateTimeFormatter PREFIX = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodeUtil() {
    }

    /** 预约编号，例如 BK20261222103012A3F9C2D1 */
    public static String orderNo() {
        return "BK" + LocalDateTime.now().format(PREFIX) + random(10);
    }

    /** 核销码，例如 VC20261222103012B7E4A9C3，长度 24 位 */
    public static String verifyCode() {
        return "VC" + LocalDateTime.now().format(PREFIX) + random(10);
    }

    /** 表单令牌，防止刷新重复提交 */
    public static String token() {
        return UUID.randomUUID().toString().replace("-", "") + Long.toString(RANDOM.nextLong(), 36);
    }

    private static String random(int length) {
        return UUID.randomUUID().toString().replace("-", "").substring(0, length).toUpperCase();
    }
}
