package com.lab.scenic.dao;

import com.lab.scenic.entity.TicketType;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** 票种数据访问。库存扣减使用带条件的原子 UPDATE，避免并发超卖 */
public class TicketTypeDao {

    private static final String SELECT = "SELECT t.*, s.name AS scenic_name FROM ticket_type t "
            + "JOIN scenic_area s ON s.id = t.scenic_id ";

    public TicketType findById(int id) {
        return findBy(id, false, null);
    }

    /** 事务内锁住票种行，读取下单时的价格和规则，防止并发修改价格 */
    public TicketType findByIdForUpdate(Connection conn, int id) {
        return findBy(id, true, conn);
    }

    private TicketType findBy(int id, boolean lock, Connection conn) {
        String sql = SELECT + "WHERE t.id = ? " + (lock ? "FOR UPDATE" : "");
        Connection own = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            Connection use = conn;
            if (use == null) {
                own = DbUtil.getConnection();
                use = own;
            }
            ps = use.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } catch (Exception e) {
            throw new RuntimeException("查询票种失败", e);
        } finally {
            DbUtil.close(own, ps, rs);
        }
    }

    public List<TicketType> listByScenic(int scenicId, boolean onlyOnSale) {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        if (scenicId > 0) {
            sql.append("AND t.scenic_id = ? ");
        }
        if (onlyOnSale) {
            sql.append("AND t.status = 1 ");
        }
        sql.append("ORDER BY t.scenic_id, t.id");
        List<TicketType> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql.toString());
            int index = 1;
            if (scenicId > 0) {
                ps.setInt(index++, scenicId);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询票种列表失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public int insert(TicketType ticket) {
        String sql = "INSERT INTO ticket_type(scenic_id,name,price,stock,valid_from,valid_to,refund_rule,description,status) "
                + "VALUES(?,?,?,?,?,?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            setParams(ps, ticket);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("新增票种失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public void update(TicketType ticket) {
        String sql = "UPDATE ticket_type SET scenic_id=?,name=?,price=?,stock=?,valid_from=?,valid_to=?,"
                + "refund_rule=?,description=?,status=? WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, ticket);
            ps.setInt(10, ticket.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("修改票种失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    public void setStatus(int id, int status) {
        String sql = "UPDATE ticket_type SET status = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("修改票种上下架状态失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM ticket_type WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("删除票种失败，可能存在订单关联", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    /**
     * 库存变更：delta 为负数表示扣减，正数表示取消订单后恢复。
     * WHERE stock + delta >= 0 由数据库原子判断，天然避免并发超卖，无需 synchronized。
     */
    public boolean adjustStock(Connection conn, int ticketId, int delta) {
        String sql = "UPDATE ticket_type SET stock = stock + ? WHERE id = ? AND stock + ? >= 0 AND status = 1";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setInt(1, delta);
            ps.setInt(2, ticketId);
            ps.setInt(3, delta);
            return ps.executeUpdate() == 1;
        } catch (Exception e) {
            throw new RuntimeException("更新库存失败", e);
        } finally {
            DbUtil.close(null, ps);
        }
    }

    private void setParams(PreparedStatement ps, TicketType t) throws Exception {
        ps.setInt(1, t.getScenicId());
        ps.setString(2, t.getName());
        ps.setBigDecimal(3, t.getPrice());
        ps.setInt(4, t.getStock());
        ps.setString(5, t.getValidFrom());
        ps.setString(6, t.getValidTo());
        ps.setString(7, t.getRefundRule());
        ps.setString(8, t.getDescription());
        ps.setInt(9, t.getStatus());
    }

    private TicketType map(ResultSet rs) throws Exception {
        TicketType t = new TicketType();
        t.setId(rs.getInt("id"));
        t.setScenicId(rs.getInt("scenic_id"));
        t.setName(rs.getString("name"));
        t.setPrice(rs.getBigDecimal("price"));
        t.setStock(rs.getInt("stock"));
        t.setValidFrom(rs.getString("valid_from"));
        t.setValidTo(rs.getString("valid_to"));
        t.setRefundRule(rs.getString("refund_rule"));
        t.setDescription(rs.getString("description"));
        t.setStatus(rs.getInt("status"));
        t.setCreateTime(rs.getString("create_time"));
        t.setUpdateTime(rs.getString("update_time"));
        t.setScenicName(rs.getString("scenic_name"));
        return t;
    }
}
