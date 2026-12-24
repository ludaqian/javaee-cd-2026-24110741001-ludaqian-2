package com.lab.scenic.controller;

import com.lab.scenic.dto.Page;
import com.lab.scenic.entity.BookingOrder;
import com.lab.scenic.entity.User;
import com.lab.scenic.service.BookingService;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 我的预约：支持状态筛选和分页，强制只查询当前登录用户的订单 */
@WebServlet("/user/orders")
public class OrderServlet extends HttpServlet {

    private final BookingService bookingService = new BookingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        int status = req.getParameter("status") == null ? 0 : ValidationUtil.integer(req, "status", 0, 4);
        int pageNo = req.getParameter("pageNo") == null ? 1 : ValidationUtil.integer(req, "pageNo", 1, 100000);
        Page<BookingOrder> page = new Page<>(pageNo, 10);
        page.setTotal(bookingService.countForUser(user.getId(), status));
        page.setData(bookingService.listForUser(user.getId(), status, page));
        req.setAttribute("page", page);
        req.setAttribute("status", status);
        req.getRequestDispatcher("/WEB-INF/views/user/orders.jsp").forward(req, resp);
    }
}
