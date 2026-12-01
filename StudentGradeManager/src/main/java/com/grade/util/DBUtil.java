package com.grade.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接工具，优先读取环境变量，其次读取 classpath 下的 db.properties。
 */
public final class DBUtil {

    private static final String CONFIG_FILE = "/db.properties";
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/student_grade_manager"
            + "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai"
            + "&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String DEFAULT_USERNAME = "root";
    private static final Properties CONFIG = loadConfig();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("未找到 MySQL JDBC 驱动，请确认 mysql-connector-j 已打包进 WEB-INF/lib", e);
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("DB_URL", DEFAULT_URL);
        String username = setting("DB_USERNAME", DEFAULT_USERNAME);
        String password = setting("DB_PASSWORD", null);
        if (password == null) {
            throw new IllegalStateException("未配置数据库密码，请设置环境变量 DB_PASSWORD 或 src/main/resources/db.properties");
        }
        return DriverManager.getConnection(url, username, password);
    }

    /** 读取 classpath 下的 db.properties，文件缺失时返回空配置。 */
    private static Properties loadConfig() {
        Properties properties = new Properties();
        try (InputStream in = DBUtil.class.getResourceAsStream(CONFIG_FILE)) {
            if (in != null) {
                properties.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("读取数据库配置文件 " + CONFIG_FILE + " 失败", e);
        }
        return properties;
    }

    /** 配置文件优先，其次环境变量，最后使用默认值。 */
    private static String setting(String name, String defaultValue) {
        String value = CONFIG.getProperty(name);
        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }
        String env = System.getenv(name);
        if (env != null && !env.trim().isEmpty()) {
            return env.trim();
        }
        return defaultValue;
    }
}
