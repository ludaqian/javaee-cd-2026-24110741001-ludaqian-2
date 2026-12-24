package com.lab.scenic.controller;

import com.lab.scenic.service.ScenicService;
import com.lab.scenic.service.TicketService;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;
import com.lab.scenic.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 后台票种管理：新增、修改、删除、上下架 */
@WebServlet("/admin/tickets")
public class AdminTicketServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();
    private final ScenicService scenicService = new ScenicService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("tickets", ticketService.listForAdmin());
        req.setAttribute("scenics", scenicService.listForAdmin());
        req.setAttribute("editId", req.getParameter("editId"));
        req.getRequestDispatcher("/WEB-INF/views/admin/tickets.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String action = ValidationUtil.str(req, "action", 20, true);
            int id = ValidationUtil.integer(req, "id", 1, Integer.MAX_VALUE);
            if ("delete".equals(action)) {
                ticketService.delete(id);
            } else if ("on".equals(action)) {
                ticketService.setStatus(id, 1);
            } else if ("off".equals(action)) {
                ticketService.setStatus(id, 0);
            } else if ("save".equals(action)) {
                ticketService.save(req);
            } else {
                throw new BizException("未知操作");
            }
            WebUtil.success(req, resp, "/admin/tickets", null);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/admin/tickets");
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, "/admin/tickets");
        }
    }
}
