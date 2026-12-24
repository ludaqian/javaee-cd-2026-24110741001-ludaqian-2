package com.lab.scenic.controller;

import com.lab.scenic.dto.BookingForm;
import com.lab.scenic.entity.BookingOrder;
import com.lab.scenic.entity.TicketType;
import com.lab.scenic.entity.User;
import com.lab.scenic.service.BookingService;
import com.lab.scenic.service.TicketService;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.CodeUtil;
import com.lab.scenic.util.ValidationUtil;
import com.lab.scenic.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 预约下单：GET 生成一次性令牌展示表单，POST 校验令牌后提交，成功后重定向防止刷新重复提交 */
@WebServlet("/user/booking")
public class BookingServlet extends HttpServlet {

    private final TicketService ticketService = new TicketService();
    private final BookingService bookingService = new BookingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int ticketId = ValidationUtil.integer(req, "ticketId", 1, Integer.MAX_VALUE);
            TicketType ticket = ticketService.find(ticketId);
            String token = CodeUtil.token();
            req.getSession().setAttribute("bookingToken", token);
            req.setAttribute("ticket", ticket);
            req.setAttribute("token", token);
            req.getRequestDispatcher("/WEB-INF/views/user/booking.jsp").forward(req, resp);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/user/tickets");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String back = backUrl(req);
        try {
            int ticketId = ValidationUtil.integer(req, "ticketId", 1, Integer.MAX_VALUE);
            checkToken(req);
            BookingForm form = buildForm(req, ticketId);
            User user = (User) req.getSession().getAttribute("user");
            BookingOrder order = bookingService.create(user, form);
            WebUtil.flash(req, "预约成功，预约编号：" + order.getOrderNo(), null);
            if (WebUtil.wantsJson(req)) {
                WebUtil.json(resp, com.lab.scenic.dto.Result.ok(order));
            } else {
                resp.sendRedirect(req.getContextPath() + "/user/orders");
            }
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, back);
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, back);
        }
    }

    /** 令牌一次性使用：取出后立即清除，浏览器刷新或回退重复提交都会失败 */
    private void checkToken(HttpServletRequest req) {
        String sessionToken = (String) req.getSession().getAttribute("bookingToken");
        String formToken = ValidationUtil.str(req, "token", 100, true);
        req.getSession().removeAttribute("bookingToken");
        if (sessionToken == null || !sessionToken.equals(formToken)) {
            throw new BizException("表单已失效，请返回预约页面重新填写，请勿重复提交");
        }
    }

    private BookingForm buildForm(HttpServletRequest req, int ticketId) {
        BookingForm form = new BookingForm();
        form.setTicketTypeId(ticketId);
        form.setScenicId(ValidationUtil.integer(req, "scenicId", 1, Integer.MAX_VALUE));
        form.setVisitDate(ValidationUtil.date(req, "visitDate"));
        form.setQuantity(ValidationUtil.integer(req, "quantity", 1, 10));
        form.setContactName(ValidationUtil.str(req, "contactName", 50, true));
        form.setContactPhone(ValidationUtil.phone(ValidationUtil.str(req, "contactPhone", 20, true)));
        return form;
    }

    private String backUrl(HttpServletRequest req) {
        String raw = req.getParameter("ticketId");
        if (raw == null || !raw.matches("\\d{1,10}")) {
            return "/user/tickets";
        }
        return "/user/booking?ticketId=" + raw;
    }
}
