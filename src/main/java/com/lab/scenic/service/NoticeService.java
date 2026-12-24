package com.lab.scenic.service;

import com.lab.scenic.dao.NoticeDao;
import com.lab.scenic.entity.Notice;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/** 公告业务 */
public class NoticeService {

    private final NoticeDao dao = new NoticeDao();

    public List<Notice> listForVisitor(int scenicId) {
        return dao.listVisible(scenicId);
    }

    public List<Notice> listAll() {
        return dao.listAll();
    }

    public void save(HttpServletRequest req) {
        Notice n = new Notice();
        n.setId(ValidationUtil.integer(req, "id", 0, Integer.MAX_VALUE));
        n.setScenicId(ValidationUtil.integer(req, "scenicId", 0, Integer.MAX_VALUE));
        n.setTitle(ValidationUtil.str(req, "title", 200, true));
        n.setContent(ValidationUtil.str(req, "content", 2000, false));
        n.setStatus(ValidationUtil.integer(req, "status", 0, 1));
        if (n.getId() == 0) {
            dao.insert(n);
        } else {
            dao.update(n);
        }
    }

    public void delete(int id) {
        if (id <= 0) {
            throw new BizException("参数不合法");
        }
        dao.delete(id);
    }
}
