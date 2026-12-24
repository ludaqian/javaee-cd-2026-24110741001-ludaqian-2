package com.lab.scenic.dao;

import com.lab.scenic.entity.GuideRoute;
import com.lab.scenic.entity.GuideRouteSpot;
import com.lab.scenic.entity.GuideSpot;
import com.lab.scenic.util.DbUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/** 导览数据访问：景点、路线及路线景点关联 */
public class GuideDao {

    public List<GuideSpot> listSpots(int scenicId, boolean onlyVisible) {
        String sql = "SELECT * FROM guide_spot WHERE scenic_id=? "
                + (onlyVisible ? "AND status=1 " : "") + "ORDER BY sort_no,id";
        List<GuideSpot> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, scenicId);
            rs = ps.executeQuery();
            while (rs.next()) {
                GuideSpot s = new GuideSpot();
                s.setId(rs.getInt("id"));
                s.setScenicId(rs.getInt("scenic_id"));
                s.setName(rs.getString("name"));
                s.setDescription(rs.getString("description"));
                s.setSuggestTime(rs.getString("suggest_time"));
                s.setMapNote(rs.getString("map_note"));
                s.setSortNo(rs.getInt("sort_no"));
                s.setStatus(rs.getInt("status"));
                list.add(s);
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询景点失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public List<GuideRoute> listRoutes(int scenicId, boolean onlyVisible) {
        String sql = "SELECT * FROM guide_route WHERE scenic_id=? "
                + (onlyVisible ? "AND status=1 " : "") + "ORDER BY sort_no,id";
        List<GuideRoute> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, scenicId);
            rs = ps.executeQuery();
            while (rs.next()) {
                GuideRoute r = new GuideRoute();
                r.setId(rs.getInt("id"));
                r.setScenicId(rs.getInt("scenic_id"));
                r.setName(rs.getString("name"));
                r.setDescription(rs.getString("description"));
                r.setEstimatedMinutes(rs.getInt("estimated_minutes"));
                r.setSortNo(rs.getInt("sort_no"));
                r.setStatus(rs.getInt("status"));
                list.add(r);
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询路线失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    /** 按 step_no 返回路线中的景点，联表得到景点名称 */
    public List<GuideRouteSpot> listRouteSpots(int routeId) {
        String sql = "SELECT rs.*, s.name AS spot_name, s.suggest_time, s.map_note "
                + "FROM guide_route_spot rs JOIN guide_spot s ON s.id=rs.spot_id "
                + "WHERE rs.route_id=? ORDER BY rs.step_no";
        List<GuideRouteSpot> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, routeId);
            rs = ps.executeQuery();
            while (rs.next()) {
                GuideRouteSpot item = new GuideRouteSpot();
                item.setId(rs.getInt("id"));
                item.setRouteId(rs.getInt("route_id"));
                item.setSpotId(rs.getInt("spot_id"));
                item.setStepNo(rs.getInt("step_no"));
                item.setNote(rs.getString("note"));
                item.setSpotName(rs.getString("spot_name"));
                item.setSuggestTime(rs.getString("suggest_time"));
                item.setMapNote(rs.getString("map_note"));
                list.add(item);
            }
            return list;
        } catch (Exception e) {
            throw new RuntimeException("查询路线景点失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    public int insertSpot(GuideSpot s) {
        String sql = "INSERT INTO guide_spot(scenic_id,name,description,suggest_time,map_note,sort_no,status) "
                + "VALUES(?,?,?,?,?,?,?)";
        return insert(sql, ps -> {
            ps.setInt(1, s.getScenicId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getDescription());
            ps.setString(4, s.getSuggestTime());
            ps.setString(5, s.getMapNote());
            ps.setInt(6, s.getSortNo());
            ps.setInt(7, s.getStatus());
        });
    }

    public void updateSpot(GuideSpot s) {
        String sql = "UPDATE guide_spot SET scenic_id=?,name=?,description=?,suggest_time=?,map_note=?,sort_no=?,status=? WHERE id=?";
        execute(sql, ps -> {
            ps.setInt(1, s.getScenicId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getDescription());
            ps.setString(4, s.getSuggestTime());
            ps.setString(5, s.getMapNote());
            ps.setInt(6, s.getSortNo());
            ps.setInt(7, s.getStatus());
            ps.setInt(8, s.getId());
        });
    }

    public int insertRoute(GuideRoute r) {
        String sql = "INSERT INTO guide_route(scenic_id,name,description,estimated_minutes,sort_no,status) "
                + "VALUES(?,?,?,?,?,?)";
        return insert(sql, ps -> {
            ps.setInt(1, r.getScenicId());
            ps.setString(2, r.getName());
            ps.setString(3, r.getDescription());
            ps.setInt(4, r.getEstimatedMinutes());
            ps.setInt(5, r.getSortNo());
            ps.setInt(6, r.getStatus());
        });
    }

    public void updateRoute(GuideRoute r) {
        String sql = "UPDATE guide_route SET scenic_id=?,name=?,description=?,estimated_minutes=?,sort_no=?,status=? WHERE id=?";
        execute(sql, ps -> {
            ps.setInt(1, r.getScenicId());
            ps.setString(2, r.getName());
            ps.setString(3, r.getDescription());
            ps.setInt(4, r.getEstimatedMinutes());
            ps.setInt(5, r.getSortNo());
            ps.setInt(6, r.getStatus());
            ps.setInt(7, r.getId());
        });
    }

    public void addRouteSpot(int routeId, int spotId, int stepNo, String note) {
        execute("INSERT INTO guide_route_spot(route_id,spot_id,step_no,note) VALUES(?,?,?,?)", ps -> {
            ps.setInt(1, routeId);
            ps.setInt(2, spotId);
            ps.setInt(3, stepNo);
            ps.setString(4, note);
        });
    }

    public void delete(String table, int id) {
        if (!"guide_spot".equals(table) && !"guide_route".equals(table) && !"guide_route_spot".equals(table)) {
            throw new IllegalArgumentException("非法表名");
        }
        execute("DELETE FROM " + table + " WHERE id=?", ps -> ps.setInt(1, id));
    }

    private int insert(String sql, PreparedSetter setter) {
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
            setter.set(ps);
            ps.executeUpdate();
            rs = ps.getGeneratedKeys();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("新增导览数据失败", e);
        } finally {
            DbUtil.close(conn, ps, rs);
        }
    }

    private void execute(String sql, PreparedSetter setter) {
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DbUtil.getConnection();
            ps = conn.prepareStatement(sql);
            setter.set(ps);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("操作导览数据失败", e);
        } finally {
            DbUtil.close(conn, ps);
        }
    }

    @FunctionalInterface
    private interface PreparedSetter {
        void set(PreparedStatement ps) throws Exception;
    }
}
