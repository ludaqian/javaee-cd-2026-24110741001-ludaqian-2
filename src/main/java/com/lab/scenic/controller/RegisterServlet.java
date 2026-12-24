package com.lab.scenic.controller;

import com.lab.scenic.service.UserService;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 游客注册 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            userService.register(req);
            WebUtil.success(req, resp, "/login", null);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/register");
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, "/register");
        }
    }
}
