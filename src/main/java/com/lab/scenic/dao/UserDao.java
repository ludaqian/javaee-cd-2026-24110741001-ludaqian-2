package com.lab.scenic.dao;

import com.lab.scenic.entity.User;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** 用户数据访问：全部使用 PreparedStatement，禁止拼接用户输入 */
public class UserDao {

    public User findByUsername(String username) {
        String sql = "SELECT * FROM `user` WHERE username = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            return rs.next() ? map(rs) : null;
        } catch (Exception e) {
            throw new RuntimeException("查询用户失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public User findById(int id) {
        String sql = "SELECT * FROM `user` WHERE id = ?";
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
            throw new RuntimeException("查询用户失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public boolean existsUsername(String username) {
        return findByUsername(username) != null;
    }

    /** 新增用户并返回自增主键 */
    public int insert(User user) {
        String sql = "INSERT INTO `user`(username,password_hash,salt,real_name,phone,role,status) VALUES(?,?,?,?,?,?,1)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getSalt());
            ps.setString(4, user.getRealName());
            ps.setString(5, user.getPhone());
            ps.setString(6, "USER");
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("注册用户失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public List<User> listAll() {
        String sql = "SELECT * FROM `user` ORDER BY id";
        List<User> list = new ArrayList<>();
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
            throw new RuntimeException("查询用户列表失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    private User map(ResultSet rs) throws Exception {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setSalt(rs.getString("salt"));
        u.setRealName(rs.getString("real_name"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        int scenicId = rs.getInt("scenic_id");
        u.setScenicId(rs.wasNull() ? null : scenicId);
        u.setStatus(rs.getInt("status"));
        u.setCreateTime(rs.getString("create_time"));
        u.setUpdateTime(rs.getString("update_time"));
        return u;
    }
}
