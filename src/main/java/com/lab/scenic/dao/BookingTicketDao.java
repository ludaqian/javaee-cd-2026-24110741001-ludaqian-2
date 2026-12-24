package com.lab.scenic.dao;

import com.lab.scenic.entity.BookingTicket;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** 预约门票明细数据访问 */
public class BookingTicketDao {

    public int insert(Connection conn, BookingTicket detail) {
        String sql = "INSERT INTO booking_ticket(order_id,order_no,ticket_type_id,ticket_name,quantity,"
                + "unit_price,subtotal,status) VALUES(?,?,?,?,?,?,?,1)";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setInt(1, detail.getOrderId());
            ps.setString(2, detail.getOrderNo());
            ps.setInt(3, detail.getTicketTypeId());
            ps.setString(4, detail.getTicketName());
            ps.setInt(5, detail.getQuantity());
            ps.setBigDecimal(6, detail.getUnitPrice());
            ps.setBigDecimal(7, detail.getSubtotal());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("创建门票明细失败", e);
        } finally {
            DbUtil.close(null, ps, rs);
        }
    }

    public void updateStatus(Connection conn, int orderId, int status) {
        String sql = "UPDATE booking_ticket SET status = ? WHERE order_id = ?";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("更新门票明细状态失败", e);
        } finally {
            DbUtil.close(null, ps);
        }
    }

    public List<BookingTicket> findByOrderId(int orderId) {
        String sql = "SELECT * FROM booking_ticket WHERE order_id = ?";
        List<BookingTicket> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, orderId);
            rs = ps.executeQuery();
            while (rs.next()) {
                BookingTicket t = new BookingTicket();
                t.setId(rs.getInt("id"));
                t.setOrderId(rs.getInt("order_id"));
                t.setOrderNo(rs.getString("order_no"));
                t.setTicketTypeId(rs.getInt("ticket_type_id"));
                t.setTicketName(rs.getString("ticket_name"));
                t.setQuantity(rs.getInt("quantity"));
                t.setUnitPrice(rs.getBigDecimal("unit_price"));
                t.setSubtotal(rs.getBigDecimal("subtotal"));
                t.setStatus(rs.getInt("status"));
                list.add(t);
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询门票明细失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }
}
