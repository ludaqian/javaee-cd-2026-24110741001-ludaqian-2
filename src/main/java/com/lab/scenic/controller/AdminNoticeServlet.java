package com.lab.scenic.controller;

import com.lab.scenic.service.NoticeService;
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

/** 后台公告管理 */
@WebServlet("/admin/notices")
public class AdminNoticeServlet extends HttpServlet {

    private final NoticeService noticeService = new NoticeService();
    private final ScenicService scenicService = new ScenicService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("notices", noticeService.listAll());
        req.setAttribute("scenics", scenicService.listForAdmin());
        req.getRequestDispatcher("/WEB-INF/views/admin/notices.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String action = ValidationUtil.str(req, "action", 20, true);
            if ("delete".equals(action)) {
                noticeService.delete(ValidationUtil.integer(req, "id", 1, Integer.MAX_VALUE));
            } else if ("save".equals(action)) {
                noticeService.save(req);
            } else {
                throw new BizException("未知操作");
            }
            WebUtil.success(req, resp, "/admin/notices", null);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, "/admin/notices");
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, "/admin/notices");
        }
    }
}
