package com.lab.scenic.controller;

import com.lab.scenic.service.StatService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 后台首页：订单、预约、核销、取消、剩余库存统计 */
@WebServlet("/admin/index")
public class AdminHomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("stats", new StatService().dashboard());
        req.getRequestDispatcher("/WEB-INF/views/admin/index.jsp").forward(req, resp);
    }
}
