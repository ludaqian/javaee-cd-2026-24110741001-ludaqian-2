package com.lab.scenic.dao;

import com.lab.scenic.entity.Notice;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** 公告数据访问 */
public class NoticeDao {

    /** 游客端：全站公告 + 当前景区公告 */
    public List<Notice> listVisible(int scenicId) {
        String sql = "SELECT n.*, s.name AS scenic_name FROM notice n "
                + "LEFT JOIN scenic_area s ON s.id=n.scenic_id "
                + "WHERE n.status=1 AND (n.scenic_id=0 OR n.scenic_id=?) "
                + "ORDER BY n.publish_time DESC, n.id DESC";
        List<Notice> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, scenicId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询公告失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public List<Notice> listAll() {
        String sql = "SELECT n.*, s.name AS scenic_name FROM notice n "
                + "LEFT JOIN scenic_area s ON s.id=n.scenic_id ORDER BY n.id DESC";
        List<Notice> list = new ArrayList<>();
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
            throw new RuntimeException("查询公告失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public int insert(Notice n) {
        String sql = "INSERT INTO notice(scenic_id,title,content,status) VALUES(?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            setParams(ps, n);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("新增公告失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public void update(Notice n) {
        String sql = "UPDATE notice SET scenic_id=?,title=?,content=?,status=? WHERE id=?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            setParams(ps, n);
            ps.setInt(5, n.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("修改公告失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    public void delete(int id) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement("DELETE FROM notice WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("删除公告失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    private void setParams(PreparedStatement ps, Notice n) throws Exception {
        ps.setInt(1, n.getScenicId());
        ps.setString(2, n.getTitle());
        ps.setString(3, n.getContent());
        ps.setInt(4, n.getStatus());
    }

    private Notice map(ResultSet rs) throws Exception {
        Notice n = new Notice();
        n.setId(rs.getInt("id"));
        n.setScenicId(rs.getInt("scenic_id"));
        n.setTitle(rs.getString("title"));
        n.setContent(rs.getString("content"));
        n.setStatus(rs.getInt("status"));
        n.setPublishTime(rs.getString("publish_time"));
        n.setCreateTime(rs.getString("create_time"));
        n.setUpdateTime(rs.getString("update_time"));
        String scenicName = rs.getString("scenic_name");
        n.setScenicName(scenicName == null ? "全站公告" : scenicName);
        return n;
    }
}
