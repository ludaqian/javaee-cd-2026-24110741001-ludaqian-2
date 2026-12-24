package com.lab.scenic.service;

import com.lab.scenic.dao.TicketTypeDao;
import com.lab.scenic.entity.TicketType;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.ValidationUtil;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** 门票业务：上下架、有效性校验、库存查询 */
public class TicketService {

    private final TicketTypeDao dao = new TicketTypeDao();

    public List<TicketType> listForVisitor(int scenicId) {
        return dao.listByScenic(scenicId, true);
    }

    public List<TicketType> listForAdmin() {
        return dao.listByScenic(0, false);
    }

    public TicketType find(int id) {
        TicketType ticket = dao.findById(id);
        if (ticket == null) {
            throw new BizException("票种不存在");
        }
        return ticket;
    }

    public void save(HttpServletRequest req) {
        int id = ValidationUtil.integer(req, "id", 0, Integer.MAX_VALUE);
        TicketType ticket = new TicketType();
        ticket.setId(id);
        ticket.setScenicId(ValidationUtil.integer(req, "scenicId", 1, Integer.MAX_VALUE));
        ticket.setName(ValidationUtil.str(req, "name", 100, true));
        try {
            BigDecimal price = new BigDecimal(ValidationUtil.str(req, "price", 10, true));
            if (price.signum() < 0) {
                throw new BizException("票价不能为负数");
            }
            ticket.setPrice(price);
        } catch (NumberFormatException e) {
            throw new BizException("票价格式不正确");
        }
        ticket.setStock(ValidationUtil.integer(req, "stock", 0, 1000000));
        String from = ValidationUtil.date(req, "validFrom").toString();
        String to = ValidationUtil.date(req, "validTo").toString();
        if (LocalDate.parse(to).isBefore(LocalDate.parse(from))) {
            throw new BizException("有效期结束日期不能早于开始日期");
        }
        ticket.setValidFrom(from);
        ticket.setValidTo(to);
        ticket.setRefundRule(ValidationUtil.str(req, "refundRule", 500, false));
        ticket.setDescription(ValidationUtil.str(req, "description", 500, false));
        ticket.setStatus(ValidationUtil.integer(req, "status", 0, 1));
        if (id == 0) {
            dao.insert(ticket);
        } else {
            find(id);
            dao.update(ticket);
        }
    }

    public void setStatus(int id, int status) {
        if (status != 0 && status != 1) {
            throw new BizException("上下架参数不合法");
        }
        find(id);
        dao.setStatus(id, status);
    }

    public void delete(int id) {
        find(id);
        dao.delete(id);
    }
}
