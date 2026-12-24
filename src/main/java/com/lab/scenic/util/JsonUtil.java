package com.lab.scenic.util;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 轻量 JSON 序列化工具：项目不引入额外 JSON 依赖，
 * 支持字符串、数字、布尔、日期、BigDecimal、Map、集合和普通 JavaBean。
 */
public final class JsonUtil {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private JsonUtil() {
    }

    public static String toJson(Object value) {
        StringBuilder sb = new StringBuilder();
        append(sb, value);
        return sb.toString();
    }

    private static void append(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String) {
            quote(sb, (String) value);
        } else if (value instanceof BigDecimal) {
            sb.append(((BigDecimal) value).toPlainString());
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof Date) {
            quote(sb, new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value));
        } else if (value instanceof LocalDateTime) {
            quote(sb, ((LocalDateTime) value).format(DATE_TIME));
        } else if (value instanceof LocalDate) {
            quote(sb, value.toString());
        } else if (value instanceof Map) {
            appendMap(sb, (Map<?, ?>) value);
        } else if (value instanceof Collection) {
            appendCollection(sb, (Collection<?>) value);
        } else if (value.getClass().isArray()) {
            appendArray(sb, value);
        } else {
            appendBean(sb, value);
        }
    }

    private static void appendMap(StringBuilder sb, Map<?, ?> map) {
        sb.append('{');
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            quote(sb, String.valueOf(entry.getKey()));
            sb.append(':');
            append(sb, entry.getValue());
        }
        sb.append('}');
    }

    private static void appendCollection(StringBuilder sb, Collection<?> list) {
        sb.append('[');
        boolean first = true;
        for (Object item : list) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            append(sb, item);
        }
        sb.append(']');
    }

    private static void appendArray(StringBuilder sb, Object array) {
        sb.append('[');
        int length = java.lang.reflect.Array.getLength(array);
        for (int i = 0; i < length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            append(sb, java.lang.reflect.Array.get(array, i));
        }
        sb.append(']');
    }

    private static void appendBean(StringBuilder sb, Object bean) {
        appendMap(sb, beanToMap(bean));
    }

    private static Map<String, Object> beanToMap(Object bean) {
        Map<String, Object> map = new LinkedHashMap<>();
        Method[] methods = bean.getClass().getMethods();
        for (Method method : methods) {
            String name = method.getName();
            boolean getter = (name.startsWith("get") && name.length() > 3)
                    || (name.startsWith("is") && name.length() > 2);
            if (!getter || method.getParameterCount() != 0 || method.getReturnType() == void.class
                    || Modifier.isStatic(method.getModifiers())) {
                continue;
            }
            String key = name.startsWith("is") ? name.substring(2) : name.substring(3);
            if ("class".equalsIgnoreCase(key)) {
                continue;
            }
            key = Character.toLowerCase(key.charAt(0)) + key.substring(1);
            try {
                map.put(key, method.invoke(bean));
            } catch (Exception e) {
                // 忽略无法读取的属性，避免单个属性影响整个响应
            }
        }
        return map;
    }

    private static void quote(StringBuilder sb, String text) {
        sb.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        sb.append('"');
    }
}
