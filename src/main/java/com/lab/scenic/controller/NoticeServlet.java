package com.lab.scenic.controller;

import com.lab.scenic.service.NoticeService;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 游客端公告与温馨提示 */
@WebServlet("/user/notices")
public class NoticeServlet extends HttpServlet {

    private final NoticeService noticeService = new NoticeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int scenicId = 0;
        if (req.getParameter("scenicId") != null) {
            scenicId = ValidationUtil.integer(req, "scenicId", 0, Integer.MAX_VALUE);
        }
        req.setAttribute("notices", noticeService.listForVisitor(scenicId));
        req.setAttribute("scenicId", scenicId);
        req.getRequestDispatcher("/WEB-INF/views/user/notices.jsp").forward(req, resp);
    }
}
