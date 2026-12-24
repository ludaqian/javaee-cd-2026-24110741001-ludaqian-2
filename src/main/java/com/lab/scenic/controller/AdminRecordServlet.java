package com.lab.scenic.controller;

import com.lab.scenic.dto.Page;
import com.lab.scenic.entity.VerificationRecord;
import com.lab.scenic.service.ScenicService;
import com.lab.scenic.service.VerificationService;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 后台核销记录查询 */
@WebServlet("/admin/records")
public class AdminRecordServlet extends HttpServlet {

    private final VerificationService verificationService = new VerificationService();
    private final ScenicService scenicService = new ScenicService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int scenicId = optional(req, "scenicId");
        int pageNo = req.getParameter("pageNo") == null ? 1 : ValidationUtil.integer(req, "pageNo", 1, 100000);
        String from = optionalStr(req, "dateFrom");
        String to = optionalStr(req, "dateTo");
        Page<VerificationRecord> page = new Page<>(pageNo, 10);
        page.setTotal(verificationService.countAll(scenicId, from, to));
        page.setData(verificationService.listAll(scenicId, from, to, page));
        req.setAttribute("page", page);
        req.setAttribute("scenics", scenicService.listForAdmin());
        req.setAttribute("scenicId", scenicId);
        req.setAttribute("dateFrom", from);
        req.setAttribute("dateTo", to);
        req.getRequestDispatcher("/WEB-INF/views/admin/records.jsp").forward(req, resp);
    }

    private int optional(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null || value.trim().isEmpty() ? 0 : ValidationUtil.integer(req, name, 0, 1000000);
    }

    private String optionalStr(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : ValidationUtil.str(req, name, 50, false);
    }
}
