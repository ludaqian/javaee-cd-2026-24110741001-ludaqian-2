package com.lab.scenic.listener;

import com.lab.scenic.util.DbUtil;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** 应用启动初始化：检查数据库连通性并输出关键配置，便于部署后快速定位问题 */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        System.out.println("===== 景区门票预约与导览系统启动 =====");
        try (Connection conn = DbUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM scenic_area")) {
            if (rs.next()) {
                System.out.println("数据库连接成功，景区数量：" + rs.getInt(1));
            }
            event.getServletContext().setAttribute("appName", "景区门票预约与导览系统");
        } catch (Exception e) {
            // 不阻断启动，便于在页面给出明确错误提示
            System.err.println("数据库连接失败，请检查 db.properties 和 MySQL 服务：" + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        System.out.println("===== 系统已停止 =====");
    }
}
