package com.poly.coffee.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * =========================================================================
 * CẤU HÌNH KẾT NỐI CƠ SỞ DỮ LIỆU MYSQL (DatabaseConfig)
 * - Đọc thông số từ src/main/resources/db.properties (hỗ trợ ghi đè qua ENV).
 * - Tự động tạo database poly_coffee nếu chưa tồn tại.
 * - Tự động thực thi src/main/resources/sql/schema.sql để tạo bảng & seed data.
 *
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public final class DatabaseConfig {

    private static final String PROPERTIES_FILE = "/db.properties";
    private static final String SCHEMA_FILE = "/sql/schema.sql";

    private static final String HOST;
    private static final String PORT;
    private static final String DB_NAME;
    private static final String USER;
    private static final String PASSWORD;

    private static volatile boolean initialized = false;

    static {
        Properties props = new Properties();
        try (InputStream in = DatabaseConfig.class.getResourceAsStream(PROPERTIES_FILE)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Không thể đọc file cấu hình " + PROPERTIES_FILE, e);
        }

        HOST = resolve("DB_HOST", props.getProperty("db.host", "localhost"));
        PORT = resolve("DB_PORT", props.getProperty("db.port", "3306"));
        DB_NAME = resolve("DB_NAME", props.getProperty("db.name", "poly_coffee"));
        USER = resolve("DB_USER", props.getProperty("db.user", "root"));
        PASSWORD = resolve("DB_PASSWORD", props.getProperty("db.password", "123456"));

        if (!DB_NAME.matches("[A-Za-z0-9_]+")) {
            throw new IllegalArgumentException("Tên database không hợp lệ: " + DB_NAME);
        }
    }

    private DatabaseConfig() {
    }

    private static String resolve(String envKey, String defaultValue) {
        String envVal = System.getenv(envKey);
        return (envVal != null && !envVal.isBlank()) ? envVal.trim() : defaultValue.trim();
    }

    private static String buildJdbcUrl() {
        return String.format(
                "jdbc:mysql://%s:%s/%s?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8",
                HOST, PORT, DB_NAME
        );
    }

    /**
     * Lấy kết nối JDBC tới database poly_coffee (tự động khởi tạo DB & bảng ở lần gọi đầu tiên).
     */
    public static Connection getConnection() throws SQLException {
        ensureInitialized();
        return DriverManager.getConnection(buildJdbcUrl(), USER, PASSWORD);
    }

    /**
     * Khởi tạo database và chạy schema.sql đúng 1 lần duy nhất.
     */
    public static void ensureInitialized() throws SQLException {
        if (initialized) {
            return;
        }
        synchronized (DatabaseConfig.class) {
            if (initialized) {
                return;
            }
            String sqlScript = loadSchemaSql();
            String cleaned = sqlScript.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .collect(Collectors.joining("\n"));
            String[] statements = cleaned.split(";");

            try (Connection conn = DriverManager.getConnection(buildJdbcUrl(), USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    String trimmed = sql.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
            initialized = true;
        }
    }

    private static String loadSchemaSql() {
        try (InputStream in = DatabaseConfig.class.getResourceAsStream(SCHEMA_FILE)) {
            if (in == null) {
                throw new IllegalStateException("Không tìm thấy file schema: " + SCHEMA_FILE);
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().collect(Collectors.joining("\n"));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Lỗi khi đọc file schema: " + SCHEMA_FILE, e);
        }
    }

    public static String getJdbcUrl() {
        return buildJdbcUrl();
    }
}
