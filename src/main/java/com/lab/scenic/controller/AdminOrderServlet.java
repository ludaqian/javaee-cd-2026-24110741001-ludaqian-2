package com.lab.scenic.controller;

import com.lab.scenic.dto.Page;
import com.lab.scenic.entity.BookingOrder;
import com.lab.scenic.service.BookingService;
import com.lab.scenic.service.ScenicService;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;
import com.lab.scenic.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 后台订单管理：按日期、状态、景区、关键字筛选并分页；管理员可审核确认 */
@WebServlet("/admin/orders")
public class AdminOrderServlet extends HttpServlet {

    private final BookingService bookingService = new BookingService();
    private final ScenicService scenicService = new ScenicService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int scenicId = optionalInt(req, "scenicId", 0);
        int status = optionalInt(req, "status", 0);
        int pageNo = optionalInt(req, "pageNo", 1);
        String from = optionalStr(req, "dateFrom");
        String to = optionalStr(req, "dateTo");
        String keyword = optionalStr(req, "keyword");
        Page<BookingOrder> page = new Page<>(pageNo, 10);
        page.setTotal(bookingService.countForAdmin(scenicId, status, from, to, keyword));
        page.setData(bookingService.listForAdmin(scenicId, status, from, to, keyword, page));
        req.setAttribute("page", page);
        req.setAttribute("scenics", scenicService.listForAdmin());
        req.setAttribute("scenicId", scenicId);
        req.setAttribute("status", status);
        req.setAttribute("dateFrom", from);
        req.setAttribute("dateTo", to);
        req.setAttribute("keyword", keyword);
        req.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String action = ValidationUtil.str(req, "action", 20, true);
            if (!"approve".equals(action)) {
                throw new BizException("未知操作");
            }
            bookingService.approve(ValidationUtil.integer(req, "orderId", 1, Integer.MAX_VALUE));
            WebUtil.success(req, resp, "/admin/orders", null);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/admin/orders");
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, "/admin/orders");
        }
    }

    private int optionalInt(HttpServletRequest req, String name, int defaultValue) {
        String value = req.getParameter(name);
        return value == null || value.trim().isEmpty() ? defaultValue : ValidationUtil.integer(req, name, 0, 1000000);
    }

    private String optionalStr(HttpServletRequest req, String name) {
        String value = req.getParameter(name);
        return value == null ? "" : ValidationUtil.str(req, name, 50, false);
    }
}
