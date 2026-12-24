package com.lab.scenic.controller;

import com.lab.scenic.entity.User;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 根路径：根据角色跳转到对应首页 */
@WebServlet("/")
public class IndexServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (user.isAdmin()) {
            resp.sendRedirect(req.getContextPath() + "/admin/index");
        } else if (user.isStaff()) {
            resp.sendRedirect(req.getContextPath() + "/staff/index");
        } else {
            resp.sendRedirect(req.getContextPath() + "/user/home");
        }
    }
}
