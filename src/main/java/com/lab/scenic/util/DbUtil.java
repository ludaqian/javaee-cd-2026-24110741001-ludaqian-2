package com.lab.scenic.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库连接工具：读取 classpath 下的 db.properties，统一获取和释放连接。
 * 采用每次请求新建连接的方式，简单可靠；事务由调用方通过 Connection 手动控制。
 */
public final class DbUtil {

    private static final Properties PROPS = new Properties();
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DbUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("缺少 db.properties 配置文件");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
            url = PROPS.getProperty("db.url");
            username = PROPS.getProperty("db.username");
            password = PROPS.getProperty("db.password");
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DbUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public static void close(Connection conn) {
        close(conn, null, null);
    }

    public static void close(Connection conn, Statement st) {
        close(conn, st, null);
    }

    public static void close(Connection conn, Statement st, java.sql.ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
            if (st != null) {
                st.close();
            }
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            // 关闭失败不影响业务，记录到日志即可
            System.err.println("[DbUtil] 关闭资源异常: " + e.getMessage());
        }
    }

    /** 回滚时忽略二次异常，避免掩盖真正的业务异常 */
    public static void rollbackQuietly(Connection conn) {
        try {
            if (conn != null) {
                conn.rollback();
            }
        } catch (SQLException e) {
            System.err.println("[DbUtil] 回滚异常: " + e.getMessage());
        }
    }
}
