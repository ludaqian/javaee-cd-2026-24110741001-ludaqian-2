package com.lab.scenic.controller;

import com.lab.scenic.entity.User;
import com.lab.scenic.service.BookingService;
import com.lab.scenic.service.NoticeService;
import com.lab.scenic.service.ScenicService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 游客首页：展示景区、公告与个人订单概览 */
@WebServlet("/user/home")
public class HomeServlet extends HttpServlet {

    private final ScenicService scenicService = new ScenicService();
    private final NoticeService noticeService = new NoticeService();
    private final BookingService bookingService = new BookingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        req.setAttribute("scenics", scenicService.listForVisitor());
        req.setAttribute("notices", noticeService.listForVisitor(0));
        req.setAttribute("myOrders", bookingService.countForUser(user.getId(), 0));
        req.setAttribute("myPending", bookingService.countForUser(user.getId(), 1));
        req.getRequestDispatcher("/WEB-INF/views/user/home.jsp").forward(req, resp);
    }
}
