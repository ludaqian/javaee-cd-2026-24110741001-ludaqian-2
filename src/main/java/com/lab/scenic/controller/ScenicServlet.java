package com.lab.scenic.controller;

import com.lab.scenic.entity.ScenicArea;
import com.lab.scenic.service.ScenicService;
import com.lab.scenic.service.TicketService;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 游客端景区列表，并附带每个景区在售票种数量 */
@WebServlet("/user/scenics")
public class ScenicServlet extends HttpServlet {

    private final ScenicService scenicService = new ScenicService();
    private final TicketService ticketService = new TicketService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ScenicArea> scenics = scenicService.listForVisitor();
        Map<Integer, Integer> ticketCounts = new LinkedHashMap<>();
        scenics.forEach(area ->
                ticketCounts.put(area.getId(), ticketService.listForVisitor(area.getId()).size()));
        req.setAttribute("scenics", scenics);
        req.setAttribute("ticketCounts", ticketCounts);
        req.getRequestDispatcher("/WEB-INF/views/user/scenics.jsp").forward(req, resp);
    }
}
