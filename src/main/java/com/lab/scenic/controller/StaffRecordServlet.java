package com.lab.scenic.controller;

import com.lab.scenic.entity.User;
import com.lab.scenic.service.VerificationService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 核销员查看当日核销明细 */
@WebServlet("/staff/records")
public class StaffRecordServlet extends HttpServlet {

    private final VerificationService verificationService = new VerificationService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User staff = (User) req.getSession().getAttribute("user");
        req.setAttribute("records", verificationService.listToday(staff));
        req.getRequestDispatcher("/WEB-INF/views/staff/records.jsp").forward(req, resp);
    }
}
