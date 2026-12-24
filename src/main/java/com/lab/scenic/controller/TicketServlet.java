package com.lab.scenic.controller;

import com.lab.scenic.service.ScenicService;
import com.lab.scenic.service.TicketService;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 游客端门票列表：可按景区筛选，展示价格、库存、有效期和退票规则 */
@WebServlet("/user/tickets")
public class TicketServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();
    private final ScenicService scenicService = new ScenicService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String raw = req.getParameter("scenicId");
        int scenicId = 0;
        if (raw != null && !raw.trim().isEmpty()) {
            scenicId = ValidationUtil.integer(req, "scenicId", 1, Integer.MAX_VALUE);
        }
        req.setAttribute("scenicId", scenicId);
        req.setAttribute("scenics", scenicService.listForVisitor());
        req.setAttribute("tickets", ticketService.listForVisitor(scenicId));
        req.getRequestDispatcher("/WEB-INF/views/user/tickets.jsp").forward(req, resp);
    }
}
