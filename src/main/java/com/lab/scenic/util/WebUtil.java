package com.lab.scenic.util;

import com.lab.scenic.dto.Result;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** 响应工具：AJAX 返回统一 JSON，普通表单提交使用重定向 + session 闪存消息 */
public final class WebUtil {

    private WebUtil() {
    }

    public static boolean wantsJson(HttpServletRequest req) {
        String ajax = req.getParameter("ajax");
        String accept = req.getHeader("Accept");
        return "1".equals(ajax) || (accept != null && accept.contains("application/json"));
    }

    public static void json(HttpServletResponse resp, Result result) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(result.toJson());
    }

    /** 成功：AJAX 返回 JSON，页面提交重定向到指定地址 */
    public static void success(HttpServletRequest req, HttpServletResponse resp, String redirectUrl, Object data)
            throws IOException {
        if (wantsJson(req)) {
            json(resp, Result.ok(data));
        } else {
            flash(req, "操作成功", null);
            resp.sendRedirect(req.getContextPath() + redirectUrl);
        }
    }

    /** 失败：AJAX 返回带业务状态码的 JSON，页面提交携带错误消息重定向 */
    public static void failure(HttpServletRequest req, HttpServletResponse resp, BizException e, String redirectUrl)
            throws IOException {
        Result result = Result.fail(e.getCode(), e.getMessage());
        if (wantsJson(req)) {
            json(resp, result);
        } else {
            flash(req, null, e.getMessage());
            resp.sendRedirect(req.getContextPath() + redirectUrl);
        }
    }

    public static void failure(HttpServletRequest req, HttpServletResponse resp, Exception e, String redirectUrl)
            throws IOException {
        System.err.println("[系统异常] " + e.getMessage());
        e.printStackTrace(System.err);
        failure(req, resp, new BizException(500, "系统繁忙，请稍后重试（" + safe(e.getMessage()) + "）"), redirectUrl);
    }

    public static void flash(HttpServletRequest req, String message, String error) {
        HttpSession session = req.getSession();
        session.setAttribute("flashMsg", message);
        session.setAttribute("flashError", error);
    }

    public static String encode(String text) {
        try {
            return URLEncoder.encode(text == null ? "" : text, StandardCharsets.UTF_8.name());
        } catch (java.io.UnsupportedEncodingException e) {
            return text == null ? "" : text;
        }
    }

    private static String safe(String message) {
        if (message == null || message.length() < 40) {
            return message == null ? "" : message;
        }
        return message.substring(0, 40);
    }
}
