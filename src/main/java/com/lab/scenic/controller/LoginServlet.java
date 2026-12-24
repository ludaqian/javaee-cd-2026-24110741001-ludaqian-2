package com.lab.scenic.controller;

import com.lab.scenic.entity.User;
import com.lab.scenic.service.UserService;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 登录：GET 显示表单，POST 校验账号密码并写入 session */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User user = userService.login(req);
            req.getSession().setAttribute("user", user);
            WebUtil.success(req, resp, homeOf(user), null);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/login");
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, "/login");
        }
    }

    private String homeOf(User user) {
        if (user.isAdmin()) {
            return "/admin/index";
        }
        return user.isStaff() ? "/staff/index" : "/user/home";
    }
}
