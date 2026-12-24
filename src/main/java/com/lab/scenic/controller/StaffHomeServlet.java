package com.lab.scenic.controller;

import com.lab.scenic.entity.User;
import com.lab.scenic.service.VerificationService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/** 核销端首页：输入核销码并查看当日核销记录 */
@WebServlet("/staff/index")
public class StaffHomeServlet extends HttpServlet {

    private final VerificationService verificationService = new VerificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User staff = (User) req.getSession().getAttribute("user");
        req.setAttribute("records", verificationService.listToday(staff));
        req.setAttribute("todayCount", verificationService.countToday(
                staff.getScenicId() == null ? 0 : staff.getScenicId(), LocalDate.now().toString()));
        req.getRequestDispatcher("/WEB-INF/views/staff/index.jsp").forward(req, resp);
    }
}
