package com.lab.scenic.dao;

import com.lab.scenic.dto.Page;
import com.lab.scenic.entity.VerificationRecord;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** 核销记录数据访问 */
public class VerificationRecordDao {

    private static final String SELECT = "SELECT v.*, s.name AS scenic_name, t.name AS ticket_name, "
            + "o.contact_name FROM verification_record v "
            + "JOIN scenic_area s ON s.id=v.scenic_id "
            + "JOIN booking_order o ON o.id=v.order_id "
            + "JOIN ticket_type t ON t.id=o.ticket_type_id ";

    public int insert(Connection conn, VerificationRecord record) {
        String sql = "INSERT INTO verification_record(order_id,order_no,verify_code,scenic_id,verifier_id,"
                + "verifier_name,quantity) VALUES(?,?,?,?,?,?,?)";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setInt(1, record.getOrderId());
            ps.setString(2, record.getOrderNo());
            ps.setString(3, record.getVerifyCode());
            ps.setInt(4, record.getScenicId());
            ps.setInt(5, record.getVerifierId());
            ps.setString(6, record.getVerifierName());
            ps.setInt(7, record.getQuantity());
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("写入核销记录失败", e);
        } finally {
            DbUtil.close(null, ps, rs);
        }
    }

    public List<VerificationRecord> listByScenicToday(int scenicId, String today) {
        String sql = SELECT + "WHERE v.scenic_id = ? AND DATE(v.verify_time) = ? ORDER BY v.id DESC";
        List<VerificationRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, scenicId);
            ps.setString(2, today);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询核销记录失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public List<VerificationRecord> listAll(int scenicId, String dateFrom, String dateTo, Page<VerificationRecord> page) {
        StringBuilder where = new StringBuilder("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (scenicId > 0) {
            where.append("AND v.scenic_id = ? ");
            params.add(scenicId);
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            where.append("AND DATE(v.verify_time) >= ? ");
            params.add(dateFrom);
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            where.append("AND DATE(v.verify_time) <= ? ");
            params.add(dateTo);
        }
        String sql = SELECT + where + "ORDER BY v.id DESC LIMIT ? OFFSET ?";
        List<VerificationRecord> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            ps.setInt(params.size() + 1, page.getPageSize());
            ps.setInt(params.size() + 2, page.getOffset());
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询核销记录失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public int countAll(int scenicId, String dateFrom, String dateTo) {
        StringBuilder where = new StringBuilder("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (scenicId > 0) {
            where.append("AND v.scenic_id = ? ");
            params.add(scenicId);
        }
        if (dateFrom != null && !dateFrom.isEmpty()) {
            where.append("AND DATE(v.verify_time) >= ? ");
            params.add(dateFrom);
        }
        if (dateTo != null && !dateTo.isEmpty()) {
            where.append("AND DATE(v.verify_time) <= ? ");
            params.add(dateTo);
        }
        String sql = "SELECT COUNT(*) FROM verification_record v " + where;
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("统计核销记录失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public int countToday(int scenicId, String today) {
        String sql = "SELECT COUNT(*) FROM verification_record WHERE (?=0 OR scenic_id=?) AND DATE(verify_time)=?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, scenicId);
            ps.setInt(2, scenicId);
            ps.setString(3, today);
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("统计当日核销失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    private VerificationRecord map(ResultSet rs) throws Exception {
        VerificationRecord v = new VerificationRecord();
        v.setId(rs.getInt("id"));
        v.setOrderId(rs.getInt("order_id"));
        v.setOrderNo(rs.getString("order_no"));
        v.setVerifyCode(rs.getString("verify_code"));
        v.setScenicId(rs.getInt("scenic_id"));
        v.setVerifierId(rs.getInt("verifier_id"));
        v.setVerifierName(rs.getString("verifier_name"));
        v.setQuantity(rs.getInt("quantity"));
        v.setVerifyTime(rs.getString("verify_time"));
        v.setCreateTime(rs.getString("create_time"));
        v.setUpdateTime(rs.getString("update_time"));
        v.setScenicName(rs.getString("scenic_name"));
        v.setTicketName(rs.getString("ticket_name"));
        v.setContactName(rs.getString("contact_name"));
        return v;
    }
}
