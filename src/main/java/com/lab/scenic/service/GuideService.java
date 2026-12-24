package com.lab.scenic.service;

import com.lab.scenic.dao.GuideDao;
import com.lab.scenic.entity.GuideRoute;
import com.lab.scenic.entity.GuideRouteSpot;
import com.lab.scenic.entity.GuideSpot;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 导览业务：游客按景区查看，管理员维护景点、路线和路线站点 */
public class GuideService {

    private final GuideDao dao = new GuideDao();

    /** 返回景点、路线以及「路线 -> 站点列表」映射，供 JSP 直接渲染 */
    public Map<String, Object> guideData(int scenicId) {
        Map<String, Object> data = new LinkedHashMap<>();
        List<GuideRoute> routes = dao.listRoutes(scenicId, true);
        Map<Integer, List<GuideRouteSpot>> steps = new LinkedHashMap<>();
        for (GuideRoute route : routes) {
            steps.put(route.getId(), dao.listRouteSpots(route.getId()));
        }
        data.put("spots", dao.listSpots(scenicId, true));
        data.put("routes", routes);
        data.put("steps", steps);
        return data;
    }

    public List<GuideSpot> listSpots(int scenicId) {
        return dao.listSpots(scenicId, false);
    }

    public List<GuideRoute> listRoutes(int scenicId) {
        return dao.listRoutes(scenicId, false);
    }

    public List<GuideRouteSpot> listRouteSpots(int routeId) {
        return dao.listRouteSpots(routeId);
    }

    public void saveSpot(HttpServletRequest req) {
        GuideSpot s = new GuideSpot();
        s.setId(ValidationUtil.integer(req, "id", 0, Integer.MAX_VALUE));
        s.setScenicId(ValidationUtil.integer(req, "scenicId", 1, Integer.MAX_VALUE));
        s.setName(ValidationUtil.str(req, "name", 100, true));
        s.setDescription(ValidationUtil.str(req, "description", 1000, false));
        s.setSuggestTime(ValidationUtil.str(req, "suggestTime", 50, false));
        s.setMapNote(ValidationUtil.str(req, "mapNote", 300, false));
        s.setSortNo(ValidationUtil.integer(req, "sortNo", 0, 9999));
        s.setStatus(ValidationUtil.integer(req, "status", 0, 1));
        if (s.getId() == 0) {
            dao.insertSpot(s);
        } else {
            dao.updateSpot(s);
        }
    }

    public void saveRoute(HttpServletRequest req) {
        GuideRoute r = new GuideRoute();
        r.setId(ValidationUtil.integer(req, "id", 0, Integer.MAX_VALUE));
        r.setScenicId(ValidationUtil.integer(req, "scenicId", 1, Integer.MAX_VALUE));
        r.setName(ValidationUtil.str(req, "name", 100, true));
        r.setDescription(ValidationUtil.str(req, "description", 1000, false));
        r.setEstimatedMinutes(ValidationUtil.integer(req, "estimatedMinutes", 0, 10080));
        r.setSortNo(ValidationUtil.integer(req, "sortNo", 0, 9999));
        r.setStatus(ValidationUtil.integer(req, "status", 0, 1));
        if (r.getId() == 0) {
            dao.insertRoute(r);
        } else {
            dao.updateRoute(r);
        }
    }

    public void addRouteSpot(HttpServletRequest req) {
        int routeId = ValidationUtil.integer(req, "routeId", 1, Integer.MAX_VALUE);
        int spotId = ValidationUtil.integer(req, "spotId", 1, Integer.MAX_VALUE);
        int stepNo = ValidationUtil.integer(req, "stepNo", 1, 99);
        dao.addRouteSpot(routeId, spotId, stepNo, ValidationUtil.str(req, "note", 300, false));
    }

    public void delete(String type, int id) {
        if (!"spot".equals(type) && !"route".equals(type) && !"routeSpot".equals(type)) {
            throw new BizException("非法的删除类型");
        }
        String table = "spot".equals(type) ? "guide_spot"
                : ("route".equals(type) ? "guide_route" : "guide_route_spot");
        dao.delete(table, id);
    }
}
