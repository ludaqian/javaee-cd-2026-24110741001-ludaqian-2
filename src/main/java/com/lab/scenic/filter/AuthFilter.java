package com.lab.scenic.filter;

import com.lab.scenic.dto.Result;
import com.lab.scenic.entity.User;
import com.lab.scenic.util.JsonUtil;
import com.lab.scenic.util.WebUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * 登录与权限校验：未登录不能访问预约/订单/核销接口；
 * 普通用户不能访问 /admin/* 和 /staff/*，核销员不能访问管理端。
 */
@WebFilter(urlPatterns = "/*", filterName = "authFilter")
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig config) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI().substring(req.getContextPath().length());

        if (isPublic(path)) {
            chain.doFilter(req, resp);
            return;
        }
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            reject(req, resp, 401, "请先登录后再访问", "/login");
            return;
        }
        if (path.startsWith("/admin/") && !user.isAdmin()) {
            reject(req, resp, 403, "无权访问后台管理功能", "/user/home");
            return;
        }
        if (path.startsWith("/staff/") && !user.isStaff()) {
            reject(req, resp, 403, "无权访问核销端", "/user/home");
            return;
        }
        chain.doFilter(req, resp);
    }

    private boolean isPublic(String path) {
        return path.equals("/") || path.equals("/index.jsp") || path.equals("/error.jsp")
                || path.startsWith("/login") || path.startsWith("/register") || path.startsWith("/logout")
                || path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/");
    }

    private void reject(HttpServletRequest req, HttpServletResponse resp, int code,
                        String message, String redirect) throws IOException {
        if (WebUtil.wantsJson(req)) {
            resp.setStatus(code);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write(JsonUtil.toJson(Result.fail(code, message)));
        } else {
            WebUtil.flash(req, null, message);
            resp.sendRedirect(req.getContextPath() + redirect);
        }
    }

    @Override
    public void destroy() {
    }
}
