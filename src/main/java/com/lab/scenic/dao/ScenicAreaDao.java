package com.lab.scenic.dao;

import com.lab.scenic.entity.ScenicArea;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** 景区数据访问 */
public class ScenicAreaDao {

    public List<ScenicArea> list(boolean onlyOpen) {
        String sql = "SELECT * FROM scenic_area " + (onlyOpen ? "WHERE status = 1 " : "")
                + "ORDER BY id";
        List<ScenicArea> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询景区失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public ScenicArea findById(int id) {
        String sql = "SELECT * FROM scenic_area WHERE id = ?";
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
            throw new RuntimeException("查询景区失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public int insert(ScenicArea area) {
        String sql = "INSERT INTO scenic_area(name,city,address,open_time,close_time,description,status) "
                + "VALUES(?,?,?,?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            setParams(ps, area);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("新增景区失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public void update(ScenicArea area) {
        String sql = "UPDATE scenic_area SET name=?,city=?,address=?,open_time=?,close_time=?,description=?,status=? WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, area);
            ps.setInt(8, area.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("修改景区失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM scenic_area WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("删除景区失败，可能存在关联数据", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    private void setParams(PreparedStatement ps, ScenicArea area) throws Exception {
        ps.setString(1, area.getName());
        ps.setString(2, area.getCity());
        ps.setString(3, area.getAddress());
        ps.setString(4, area.getOpenTime());
        ps.setString(5, area.getCloseTime());
        ps.setString(6, area.getDescription());
        ps.setInt(7, area.getStatus());
    }

    private ScenicArea map(ResultSet rs) throws Exception {
        ScenicArea a = new ScenicArea();
        a.setId(rs.getInt("id"));
        a.setName(rs.getString("name"));
        a.setCity(rs.getString("city"));
        a.setAddress(rs.getString("address"));
        a.setOpenTime(rs.getString("open_time"));
        a.setCloseTime(rs.getString("close_time"));
        a.setDescription(rs.getString("description"));
        a.setStatus(rs.getInt("status"));
        a.setCreateTime(rs.getString("create_time"));
        a.setUpdateTime(rs.getString("update_time"));
        return a;
    }
}
