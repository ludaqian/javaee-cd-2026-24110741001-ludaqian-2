package com.lab.scenic.controller;

import com.lab.scenic.entity.ScenicArea;
import com.lab.scenic.service.GuideService;
import com.lab.scenic.service.ScenicService;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/** 游客端导览：按景区查看景点介绍、推荐路线和游览建议 */
@WebServlet("/user/guide")
public class GuideServlet extends HttpServlet {

    private final GuideService guideService = new GuideService();
    private final ScenicService scenicService = new ScenicService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ScenicArea> scenics = scenicService.listForVisitor();
        int scenicId;
        if (req.getParameter("scenicId") == null) {
            scenicId = scenics.isEmpty() ? 0 : scenics.get(0).getId();
        } else {
            scenicId = ValidationUtil.integer(req, "scenicId", 1, Integer.MAX_VALUE);
        }
        Map<String, Object> data = guideService.guideData(scenicId);
        req.setAttribute("scenics", scenics);
        req.setAttribute("scenicId", scenicId);
        req.setAttribute("spots", data.get("spots"));
        req.setAttribute("routes", data.get("routes"));
        req.setAttribute("steps", data.get("steps"));
        req.getRequestDispatcher("/WEB-INF/views/user/guide.jsp").forward(req, resp);
    }
}
