package com.lab.scenic.controller;

import com.lab.scenic.entity.BookingOrder;
import com.lab.scenic.entity.User;
import com.lab.scenic.entity.VerificationRecord;
import com.lab.scenic.service.VerificationService;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;
import com.lab.scenic.util.WebUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 核销接口：支持预约编号或核销码，成功后重定向避免刷新重复核销 */
@WebServlet("/staff/verify")
public class VerifyServlet extends HttpServlet {

    private final VerificationService verificationService = new VerificationService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            String code = ValidationUtil.str(req, "code", 40, true);
            User staff = (User) req.getSession().getAttribute("user");
            VerificationRecord record = verificationService.verify(code, staff);
            BookingOrder order = verificationService.findOrder(record.getOrderId());
            String message = "核销成功：" + order.getOrderNo() + "，" + order.getTicketName()
                    + " × " + order.getQuantity() + "，游客：" + order.getContactName();
            WebUtil.flash(req, message, null);
            if (WebUtil.wantsJson(req)) {
                WebUtil.json(resp, com.lab.scenic.dto.Result.ok(record));
            } else {
                resp.sendRedirect(req.getContextPath() + "/staff/index");
            }
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/staff/index");
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, "/staff/index");
        }
    }
}
