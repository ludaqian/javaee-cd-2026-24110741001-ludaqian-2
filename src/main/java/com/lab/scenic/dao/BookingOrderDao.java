package com.lab.scenic.dao;

import com.lab.scenic.dto.Page;
import com.lab.scenic.entity.BookingOrder;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 预约订单数据访问：列表查询支持日期、状态、景区筛选和分页 */
public class BookingOrderDao {

    private static final String SELECT = "SELECT o.*, s.name AS scenic_name, t.name AS ticket_name "
            + "FROM booking_order o JOIN scenic_area s ON s.id=o.scenic_id "
            + "JOIN ticket_type t ON t.id=o.ticket_type_id ";

    public BookingOrder findById(int id) {
        return findOne(SELECT + "WHERE o.id = ?", id);
    }

    public BookingOrder findByOrderNo(String orderNo) {
        String sql = SELECT + "WHERE o.order_no = ?";
        return queryOne(sql, orderNo);
    }

    public BookingOrder findByVerifyCode(String code) {
        String sql = SELECT + "WHERE o.verify_code = ?";
        return queryOne(sql, code);
    }

    private BookingOrder findOne(String sql, int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } catch (Exception e) {
            throw new RuntimeException("查询订单失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    private BookingOrder queryOne(String sql, String key) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, key);
            rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } catch (Exception e) {
            throw new RuntimeException("查询订单失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    /** 事务内锁定订单，防止并发核销与取消同时通过状态校验 */
    public BookingOrder findByCodeForUpdate(Connection conn, String code) {
        String sql = SELECT + "WHERE o.verify_code = ? OR o.order_no = ? FOR UPDATE";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, code);
            ps.setString(2, code);
            rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } catch (Exception e) {
            throw new RuntimeException("查询订单失败", e);
        } finally {
            DbUtil.close(null, ps, rs);
        }
    }

    /** 取消订单时锁定行并校验归属，防止越权或并发重复取消 */
    public BookingOrder findForCancel(Connection conn, int orderId, int userId) {
        String sql = SELECT + "WHERE o.id = ? AND o.user_id = ? FOR UPDATE";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            ps.setInt(2, userId);
            rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } catch (Exception e) {
            throw new RuntimeException("查询订单失败", e);
        } finally {
            DbUtil.close(null, ps, rs);
        }
    }

    /** 同一用户、同一票种、同一日期的未取消订单只允许存在一条 */
    public int countDuplicate(Connection conn, int userId, int ticketId, String visitDate) {
        String sql = "SELECT COUNT(*) FROM booking_order WHERE user_id=? AND ticket_type_id=? "
                + "AND visit_date=? AND status IN (1,2,4)";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, ticketId);
            ps.setString(3, visitDate);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("校验重复预约失败", e);
        } finally {
            DbUtil.close(null, ps, rs);
        }
    }

    public int insert(Connection conn, BookingOrder order) {
        String sql = "INSERT INTO booking_order(order_no,verify_code,user_id,scenic_id,ticket_type_id,"
                + "visit_date,quantity,total_amount,contact_name,contact_phone,status) VALUES(?,?,?,?,?,?,?,?,?,?,1)";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setString(1, order.getOrderNo());
            ps.setString(2, order.getVerifyCode());
            ps.setInt(3, order.getUserId());
            ps.setInt(4, order.getScenicId());
            ps.setInt(5, order.getTicketTypeId());
            ps.setString(6, order.getVisitDate());
            ps.setInt(7, order.getQuantity());
            ps.setBigDecimal(8, order.getTotalAmount());
            ps.setString(9, order.getContactName());
            ps.setString(10, order.getContactPhone());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("创建预约订单失败", e);
        } finally {
            DbUtil.close(null, ps, rs);
        }
    }

    public void updateStatus(Connection conn, int orderId, int status) {
        String sql = "UPDATE booking_order SET status = ? WHERE id = ?";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("更新订单状态失败", e);
        } finally {
            DbUtil.close(null, ps);
        }
    }

    /** 非事务场景下的状态更新（管理员审核确认） */
    public void updateStatusPlain(int orderId, int status) {
        String sql = "UPDATE booking_order SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("更新订单状态失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    public void expireStale() {
        String sql = "UPDATE booking_order SET status=4 WHERE status=1 AND visit_date < CURDATE()";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("更新过期订单失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    /** 条件由固定片段拼接，用户输入只作为 PreparedStatement 参数绑定 */
    private String buildWhere(Integer userId, int scenicId, int status, String dateFrom,
                              String dateTo, String keyword, List<Object> params) {
        StringBuilder sb = new StringBuilder("WHERE 1=1 ");
        if (userId != null && userId > 0) {
            sb.append("AND o.user_id = ? ");
            params.add(userId);
        }
        if (scenicId > 0) {
            sb.append("AND o.scenic_id = ? ");
            params.add(scenicId);
        }
        if (status > 0) {
            sb.append("AND o.status = ? ");
            params.add(status);
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            sb.append("AND o.visit_date >= ? ");
            params.add(dateFrom);
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            sb.append("AND o.visit_date <= ? ");
            params.add(dateTo);
        }
        if (keyword != null && !keyword.isEmpty()) {
            sb.append("AND (o.order_no LIKE ? OR o.verify_code LIKE ? OR o.contact_name LIKE ?) ");
            String like = "%" + keyword + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        return sb.toString();
    }

    private void bind(PreparedStatement ps, List<Object> params, int offset) throws Exception {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(offset + i, params.get(i));
        }
    }

    public List<BookingOrder> list(Integer userId, int scenicId, int status, String dateFrom,
                                   String dateTo, String keyword, Page<BookingOrder> page) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(userId, scenicId, status, dateFrom, dateTo, keyword, params);
        String sql = SELECT + where + "ORDER BY o.id DESC LIMIT ? OFFSET ?";
        List<BookingOrder> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, params, 1);
            ps.setInt(params.size() + 1, page.getPageSize());
            ps.setInt(params.size() + 2, page.getOffset());
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询订单列表失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public int count(Integer userId, int scenicId, int status, String dateFrom,
                     String dateTo, String keyword) {
        List<Object> params = new ArrayList<>();
        String where = buildWhere(userId, scenicId, status, dateFrom, dateTo, keyword, params);
        String sql = "SELECT COUNT(*) FROM booking_order o " + where;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            bind(ps, params, 1);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("统计订单数量失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    /** 管理端首页统计：一次查询得到各状态数量 */
    public Map<String, Object> stats() {
        String sql = "SELECT COUNT(*) AS total, SUM(status=1) AS pending, SUM(status=2) AS used, "
                + "SUM(status=3) AS canceled, SUM(status=4) AS expired, "
                + "COALESCE(SUM(CASE WHEN status IN (1,2) THEN quantity ELSE 0 END),0) AS sold "
                + "FROM booking_order";
        Map<String, Object> result = new LinkedHashMap<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                String[] keys = {"total", "pending", "used", "canceled", "expired", "sold"};
                for (String key : keys) {
                    result.put(key, rs.getInt(key));
                }
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("统计订单失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    private BookingOrder map(ResultSet rs) throws Exception {
        BookingOrder o = new BookingOrder();
        o.setId(rs.getInt("id"));
        o.setOrderNo(rs.getString("order_no"));
        o.setVerifyCode(rs.getString("verify_code"));
        o.setUserId(rs.getInt("user_id"));
        o.setScenicId(rs.getInt("scenic_id"));
        o.setTicketTypeId(rs.getInt("ticket_type_id"));
        o.setVisitDate(rs.getString("visit_date"));
        o.setQuantity(rs.getInt("quantity"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setContactName(rs.getString("contact_name"));
        o.setContactPhone(rs.getString("contact_phone"));
        o.setStatus(rs.getInt("status"));
        o.setCreateTime(rs.getString("create_time"));
        o.setUpdateTime(rs.getString("update_time"));
        o.setScenicName(rs.getString("scenic_name"));
        o.setTicketName(rs.getString("ticket_name"));
        return o;
    }
}
