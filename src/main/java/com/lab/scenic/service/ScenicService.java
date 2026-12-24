package com.lab.scenic.service;

import com.lab.scenic.dao.ScenicAreaDao;
import com.lab.scenic.entity.ScenicArea;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/** 景区信息服务 */
public class ScenicService {

    private final ScenicAreaDao dao = new ScenicAreaDao();

    public List<ScenicArea> listForVisitor() {
        return dao.list(true);
    }

    public List<ScenicArea> listForAdmin() {
        return dao.list(false);
    }

    public ScenicArea find(int id) {
        ScenicArea area = dao.findById(id);
        if (area == null) {
            throw new BizException("景区不存在");
        }
        return area;
    }

    public void save(HttpServletRequest req) {
        int id = ValidationUtil.integer(req, "id", 0, Integer.MAX_VALUE);
        ScenicArea area = new ScenicArea();
        area.setId(id);
        area.setName(ValidationUtil.str(req, "name", 100, true));
        area.setCity(ValidationUtil.str(req, "city", 50, true));
        area.setAddress(ValidationUtil.str(req, "address", 200, false));
        area.setOpenTime(ValidationUtil.str(req, "openTime", 20, true));
        area.setCloseTime(ValidationUtil.str(req, "closeTime", 20, true));
        area.setDescription(ValidationUtil.str(req, "description", 1000, false));
        area.setStatus(ValidationUtil.integer(req, "status", 0, 1));
        if (id == 0) {
            dao.insert(area);
        } else {
            find(id);
            dao.update(area);
        }
    }

    public void delete(int id) {
        find(id);
        dao.delete(id);
    }
}
