package com.lab.scenic.service;

import com.lab.scenic.dao.BookingOrderDao;
import com.lab.scenic.dao.BookingTicketDao;
import com.lab.scenic.dao.VerificationRecordDao;
import com.lab.scenic.dto.Page;
import com.lab.scenic.entity.BookingOrder;
import com.lab.scenic.entity.User;
import com.lab.scenic.entity.VerificationRecord;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;

/**
 * 核销业务：采用「整单核销」方案。
 * 理由：本系统一张预约单对应一种票种和多张同日门票，核销码唯一标识整张订单；
 * 整单核销能使订单状态、明细状态、核销记录三者始终一致，
 * 也避免分批核销带来的部分状态、尾票遗留和重复核销判断复杂度。
 */
public class VerificationService {

    private final BookingOrderDao orderDao = new BookingOrderDao();
    private final BookingTicketDao detailDao = new BookingTicketDao();
    private final VerificationRecordDao recordDao = new VerificationRecordDao();

    public VerificationRecord verify(String code, User staff) {
        if (code == null || code.trim().isEmpty() || code.length() > 40) {
            throw new BizException("请输入正确的预约编号或核销码");
        }
        code = code.trim();
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BookingOrder order = orderDao.findByCodeForUpdate(conn, code);
            checkOrder(order, staff);

            VerificationRecord record = new VerificationRecord();
            record.setOrderId(order.getId());
            record.setOrderNo(order.getOrderNo());
            record.setVerifyCode(order.getVerifyCode());
            record.setScenicId(order.getScenicId());
            record.setVerifierId(staff.getId());
            record.setVerifierName(staff.getRealName() == null ? staff.getUsername() : staff.getRealName());
            record.setQuantity(order.getQuantity());
            recordDao.insert(conn, record);
            orderDao.updateStatus(conn, order.getId(), 2);
            detailDao.updateStatus(conn, order.getId(), 2);
            conn.commit();
            return record;
        } catch (BizException e) {
            DbUtil.rollbackQuietly(conn);
            throw e;
        } catch (Exception e) {
            DbUtil.rollbackQuietly(conn);
            System.err.println("[核销失败] " + e.getMessage());
            throw new BizException(500, "核销失败，请稍后重试");
        } finally {
            DbUtil.close(conn);
        }
    }

    private void checkOrder(BookingOrder order, User staff) {
        if (order == null) {
            throw new BizException("核销码或预约编号不存在");
        }
        if (staff.getScenicId() != null && staff.getScenicId() > 0
                && order.getScenicId() != staff.getScenicId()) {
            throw new BizException(403, "非本景区订单，禁止核销");
        }
        if (order.getStatus() == 2) {
            throw new BizException("该订单已核销，请勿重复核销");
        }
        if (order.getStatus() == 3) {
            throw new BizException("该订单已取消，不能核销");
        }
        if (order.getStatus() == 4 || LocalDate.parse(order.getVisitDate()).isBefore(LocalDate.now())) {
            throw new BizException("该订单已过期，不能核销");
        }
        if (LocalDate.parse(order.getVisitDate()).isAfter(LocalDate.now())) {
            throw new BizException("尚未到预约日期，不能提前核销");
        }
    }

    public List<VerificationRecord> listToday(User staff) {
        String today = LocalDate.now().toString();
        if (staff.getScenicId() != null && staff.getScenicId() > 0) {
            return recordDao.listByScenicToday(staff.getScenicId(), today);
        }
        Page<VerificationRecord> page = new Page<>(1, 200);
        page.setData(recordDao.listAll(0, today, today, page));
        return page.getData();
    }

    public List<VerificationRecord> listAll(int scenicId, String from, String to, Page<VerificationRecord> page) {
        return recordDao.listAll(scenicId, from, to, page);
    }

    public int countAll(int scenicId, String from, String to) {
        return recordDao.countAll(scenicId, from, to);
    }

    public int countToday(int scenicId, String today) {
        return recordDao.countToday(scenicId, today);
    }

    public BookingOrder findOrder(int id) {
        return orderDao.findById(id);
    }
}
