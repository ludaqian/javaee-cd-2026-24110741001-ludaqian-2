package com.lab.scenic.service;

import com.lab.scenic.dao.TicketTypeDao;
import com.lab.scenic.dao.UserDao;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** 管理端统计：订单数量、预约数量、核销数量、取消数量、剩余库存 */
public class StatService {

    private final BookingService bookingService = new BookingService();
    private final VerificationService verificationService = new VerificationService();

    public Map<String, Object> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.putAll(bookingService.stats());
        data.put("stock", totalStock());
        data.put("verified", verificationService.countToday(0, LocalDate.now().toString()));
        data.put("userCount", new UserDao().listAll().size());
        return data;
    }

    /** 剩余库存按所有票种汇总，只统计上架票种 */
    private int totalStock() {
        String sql = "SELECT COALESCE(SUM(stock),0) FROM ticket_type WHERE status=1";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("统计库存失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }
}
