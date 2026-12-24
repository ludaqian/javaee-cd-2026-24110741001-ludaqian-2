package com.lab.scenic.controller;

import com.lab.scenic.service.GuideService;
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
import java.util.LinkedHashMap;
import java.util.Map;

/** 后台导览管理：景点、路线和路线站点 */
@WebServlet("/admin/guide")
public class AdminGuideServlet extends HttpServlet {

    private final GuideService guideService = new GuideService();
    private final ScenicService scenicService = new ScenicService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int scenicId = 0;
        if (req.getParameter("scenicId") != null) {
            scenicId = ValidationUtil.integer(req, "scenicId", 1, Integer.MAX_VALUE);
        }
        if (scenicId == 0 && !scenicService.listForAdmin().isEmpty()) {
            scenicId = scenicService.listForAdmin().get(0).getId();
        }
        Map<Integer, java.util.List<com.lab.scenic.entity.GuideRouteSpot>> steps = new LinkedHashMap<>();
        guideService.listRoutes(scenicId).forEach(route ->
                steps.put(route.getId(), guideService.listRouteSpots(route.getId())));
        req.setAttribute("scenicId", scenicId);
        req.setAttribute("scenics", scenicService.listForAdmin());
        req.setAttribute("spots", guideService.listSpots(scenicId));
        req.setAttribute("routes", guideService.listRoutes(scenicId));
        req.setAttribute("steps", steps);
        req.getRequestDispatcher("/WEB-INF/views/admin/guide.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String raw = req.getParameter("scenicId");
        int scenicId = raw != null && raw.matches("\\d{1,10}") ? Integer.parseInt(raw) : 0;
        String back = "/admin/guide" + (scenicId > 0 ? "?scenicId=" + scenicId : "");
        try {
            String action = ValidationUtil.str(req, "action", 30, true);
            switch (action) {
                case "spotSave": guideService.saveSpot(req); break;
                case "routeSave": guideService.saveRoute(req); break;
                case "routeSpotAdd": guideService.addRouteSpot(req); break;
                case "delete":
                    guideService.delete(ValidationUtil.str(req, "type", 20, true),
                            ValidationUtil.integer(req, "id", 1, Integer.MAX_VALUE));
                    break;
                default: throw new BizException("未知操作");
            }
            WebUtil.success(req, resp, back, null);
        } catch (BizException e) {
            WebUtil.failure(req, resp, e, back);
        } catch (Exception e) {
            WebUtil.failure(req, resp, e, back);
        }
    }
}
