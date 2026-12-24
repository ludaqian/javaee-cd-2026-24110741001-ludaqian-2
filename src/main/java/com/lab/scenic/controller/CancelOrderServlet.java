package com.lab.scenic.controller;

import com.lab.scenic.entity.User;
import com.lab.scenic.service.BookingService;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;
import com.lab.scenic.util.WebUtil;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** 取消预约：订单归属校验在 service 的事务中完成，防止越权取消他人订单 */
@WebServlet("/user/order/cancel")
public class CancelOrderServlet extends HttpServlet {

    private final BookingService bookingService = new BookingService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            int orderId = ValidationUtil.integer(req, "orderId", 1, Integer.MAX_VALUE);
            User user = (User) req.getSession().getAttribute("user");
            bookingService.cancel(orderId, user.getId());
            WebUtil.success(req, resp, "/user/orders", null);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/user/orders");
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, "/user/orders");
        }
    }
}
