package com.lab.scenic.service;

import com.lab.scenic.dao.BookingOrderDao;
import com.lab.scenic.dao.BookingTicketDao;
import com.lab.scenic.dao.TicketTypeDao;
import com.lab.scenic.dto.BookingForm;
import com.lab.scenic.dto.Page;
import com.lab.scenic.entity.BookingOrder;
import com.lab.scenic.entity.BookingTicket;
import com.lab.scenic.entity.TicketType;
import com.lab.scenic.entity.User;
import com.lab.scenic.util.BizException;
import com.lab.scenic.util.CodeUtil;
import com.lab.scenic.util.DbUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 预约核心业务：下单、取消、过期处理、订单查询。
 * 并发方案说明：对票种行加 FOR UPDATE 锁 + 条件原子 UPDATE(stock >= 数量)，
 * 两者结合保证同一时刻只有一个请求能成功扣减，既不会超卖也不需要全局锁。
 */
public class BookingService {

    private final TicketTypeDao ticketDao = new TicketTypeDao();
    private final BookingOrderDao orderDao = new BookingOrderDao();
    private final BookingTicketDao detailDao = new BookingTicketDao();

    public BookingOrder create(User user, BookingForm form) {
        validateForm(form);
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);

            TicketType ticket = ticketDao.findByIdForUpdate(conn, form.getTicketTypeId());
            if (ticket == null || ticket.getStatus() != 1) {
                throw new BizException("该票种不存在或已下架");
            }
            if (ticket.getScenicId() != form.getScenicId()) {
                throw new BizException("票种与景区不匹配");
            }
            LocalDate visit = form.getVisitDate();
            if (visit.isBefore(LocalDate.parse(ticket.getValidFrom()))
                    || visit.isAfter(LocalDate.parse(ticket.getValidTo()))) {
                throw new BizException("预约日期不在票种可预约有效期内");
            }
            if (orderDao.countDuplicate(conn, user.getId(), ticket.getId(), visit.toString()) > 0) {
                throw new BizException("同一日期同一票种不能重复预约");
            }
            // 条件更新失败说明库存被其他请求抢先扣完，直接回滚，绝不产生超卖订单
            if (!ticketDao.adjustStock(conn, ticket.getId(), -form.getQuantity())) {
                throw new BizException("库存不足，请减少数量或选择其他日期");
            }

            BookingOrder order = buildOrder(user, form, ticket);
            order.setId(orderDao.insert(conn, order));
            detailDao.insert(conn, buildDetail(order, ticket));
            conn.commit();
            return order;
        } catch (BizException e) {
            DbUtil.rollbackQuietly(conn);
            throw e;
        } catch (Exception e) {
            DbUtil.rollbackQuietly(conn);
            System.err.println("[预约失败] " + e.getMessage());
            throw new BizException(500, "预约失败，请稍后重试");
        } finally {
            DbUtil.close(conn);
        }
    }

    private void validateForm(BookingForm form) {
        LocalDate today = LocalDate.now();
        if (form.getVisitDate() == null || form.getVisitDate().isBefore(today)) {
            throw new BizException("预约日期不能早于今天");
        }
        if (form.getVisitDate().isAfter(today.plusDays(60))) {
            throw new BizException("暂不支持预约 60 天以后的门票");
        }
        if (form.getQuantity() < 1 || form.getQuantity() > 10) {
            throw new BizException("每次预约数量必须在 1 到 10 张之间");
        }
        if (form.getContactName() == null || form.getContactName().isEmpty()
                || form.getContactPhone() == null || !form.getContactPhone().matches("1[3-9]\\d{9}")) {
            throw new BizException("游客姓名或手机号不合法");
        }
    }

    private BookingOrder buildOrder(User user, BookingForm form, TicketType ticket) {
        BookingOrder order = new BookingOrder();
        order.setOrderNo(CodeUtil.orderNo());
        order.setVerifyCode(CodeUtil.verifyCode());
        order.setUserId(user.getId());
        order.setScenicId(ticket.getScenicId());
        order.setTicketTypeId(ticket.getId());
        order.setVisitDate(form.getVisitDate().toString());
        order.setQuantity(form.getQuantity());
        order.setTotalAmount(ticket.getPrice().multiply(BigDecimal.valueOf(form.getQuantity())));
        order.setContactName(form.getContactName());
        order.setContactPhone(form.getContactPhone());
        order.setStatus(1);
        return order;
    }

    private BookingTicket buildDetail(BookingOrder order, TicketType ticket) {
        BookingTicket detail = new BookingTicket();
        detail.setOrderId(order.getId());
        detail.setOrderNo(order.getOrderNo());
        detail.setTicketTypeId(ticket.getId());
        detail.setTicketName(ticket.getName());
        detail.setQuantity(order.getQuantity());
        detail.setUnitPrice(ticket.getPrice());
        detail.setSubtotal(order.getTotalAmount());
        return detail;
    }

    /** 取消订单：订单归属校验放在 SELECT ... FOR UPDATE 中，杜绝越权和并发重复取消 */
    public void cancel(int orderId, int userId) {
        Connection conn = null;
        try {
            conn = DbUtil.getConnection();
            conn.setAutoCommit(false);
            BookingOrder order = orderDao.findForCancel(conn, orderId, userId);
            if (order == null) {
                throw new BizException(403, "订单不存在或不属于当前用户");
            }
            if (order.getStatus() != 1) {
                throw new BizException("只有待使用订单可以取消，当前状态：" + order.getStatusText());
            }
            if (LocalDate.parse(order.getVisitDate()).isBefore(LocalDate.now())) {
                throw new BizException("订单已过期，无法取消");
            }
            if (!ticketDao.adjustStock(conn, order.getTicketTypeId(), order.getQuantity())) {
                throw new BizException("恢复库存失败，请联系管理员");
            }
            orderDao.updateStatus(conn, orderId, 3);
            detailDao.updateStatus(conn, orderId, 3);
            conn.commit();
        } catch (BizException e) {
            DbUtil.rollbackQuietly(conn);
            throw e;
        } catch (Exception e) {
            DbUtil.rollbackQuietly(conn);
            System.err.println("[取消预约失败] " + e.getMessage());
            throw new BizException(500, "取消失败，请稍后重试");
        } finally {
            DbUtil.close(conn);
        }
    }

    public void expireStale() {
        orderDao.expireStale();
    }

    public List<BookingOrder> listForUser(int userId, int status, Page<BookingOrder> page) {
        expireStale();
        return orderDao.list(userId, 0, status, null, null, null, page);
    }

    public int countForUser(int userId, int status) {
        return orderDao.count(userId, 0, status, null, null, null);
    }

    public List<BookingOrder> listForAdmin(int scenicId, int status, String dateFrom, String dateTo,
                                           String keyword, Page<BookingOrder> page) {
        expireStale();
        return orderDao.list(null, scenicId, status, dateFrom, dateTo, keyword, page);
    }

    public int countForAdmin(int scenicId, int status, String dateFrom, String dateTo, String keyword) {
        return orderDao.count(null, scenicId, status, dateFrom, dateTo, keyword);
    }

    public BookingOrder find(int id) {
        BookingOrder order = orderDao.findById(id);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        return order;
    }

    public Map<String, Object> stats() {
        return orderDao.stats();
    }

    public void approve(int orderId) {
        BookingOrder order = find(orderId);
        if (order.getStatus() != 1) {
            throw new BizException("只有待使用订单可以审核通过");
        }
        // 管理员审核仅确认订单有效，状态保持待使用，等待游客入园核销
        orderDao.updateStatusPlain(orderId, 1);
    }
}
