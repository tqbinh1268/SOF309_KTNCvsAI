package com.poly.coffee.services;

import com.poly.coffee.config.DatabaseConfig;
import com.poly.coffee.models.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * =========================================================================
 * DỊCH VỤ XÁC THỰC NGƯỜI DÙNG (AuthService) - KẾT NỐI MYSQL QUA JDBC
 * Lưu trữ và truy vấn trực tiếp bảng users trong database poly_coffee.
 * 
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public class AuthService {

    /**
     * Đăng ký tài khoản mới.
     * Ném IllegalArgumentException nếu dữ liệu không hợp lệ.
     */
    public User register(String fullname, String username, String password, String confirmPassword, String phone) {
        // 1. Kiểm tra bỏ trống họ tên
        if (fullname == null || fullname.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập họ và tên!");
        }

        // 2. Kiểm tra bỏ trống username
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập!");
        }

        // 3. Kiểm tra bỏ trống mật khẩu
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu!");
        }

        // 4. Kiểm tra độ dài mật khẩu tối thiểu 6 ký tự
        if (password.length() < 6) {
            throw new IllegalArgumentException("Mật khẩu phải từ 6 ký tự trở lên!");
        }

        // 5. Kiểm tra mật khẩu xác nhận
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp!");
        }

        // 6. Kiểm tra số điện thoại (Chuẩn Việt Nam: 10 chữ số, bắt đầu bằng 0)
        if (phone == null || !phone.matches("^0\\d{9}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ! (Phải đủ 10 số và bắt đầu bằng số 0)");
        }

        String cleanFullname = fullname.trim();
        String cleanUsername = username.trim().toLowerCase();
        String cleanPhone = phone.trim();
        String defaultRole = "CUSTOMER";

        try (Connection conn = DatabaseConfig.getConnection()) {
            // 7. Kiểm tra trùng lặp tên đăng nhập
            String checkSql = "SELECT COUNT(*) FROM users WHERE LOWER(username) = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, cleanUsername);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalArgumentException("Tên đăng nhập '" + username + "' đã tồn tại!");
                    }
                }
            }

            // Tạo User và lưu vào bảng users
            String insertSql = "INSERT INTO users (fullname, username, password, phone, role) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                insertStmt.setString(1, cleanFullname);
                insertStmt.setString(2, cleanUsername);
                insertStmt.setString(3, password);
                insertStmt.setString(4, cleanPhone);
                insertStmt.setString(5, defaultRole);
                insertStmt.executeUpdate();

                long generatedId = 0;
                try (ResultSet keys = insertStmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedId = keys.getLong(1);
                    }
                }
                return new User(generatedId, cleanFullname, cleanUsername, password, cleanPhone, defaultRole);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi đăng ký tài khoản: " + e.getMessage(), e);
        }
    }

    /**
     * Đăng nhập hệ thống.
     * Ném IllegalArgumentException nếu sai tài khoản / mật khẩu.
     */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập!");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu!");
        }

        String cleanUsername = username.trim().toLowerCase();
        String sql = "SELECT id, fullname, username, password, phone, role FROM users WHERE LOWER(username) = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cleanUsername);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String dbPassword = rs.getString("password");
                    if (password.equals(dbPassword)) {
                        return mapRow(rs);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi đăng nhập: " + e.getMessage(), e);
        }

        throw new IllegalArgumentException("Tài khoản hoặc mật khẩu không chính xác!");
    }

    /**
     * Xóa sạch dữ liệu (dùng cho setUp() trong Unit Test).
     */
    public void clear() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("TRUNCATE TABLE users");
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi xóa bảng users: " + e.getMessage(), e);
        }
    }

    /**
     * Đếm tổng số lượng user hiện có.
     */
    public int count() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi đếm users: " + e.getMessage(), e);
        }
    }

    /**
     * Lấy toàn bộ danh sách user.
     */
    public List<User> getAllUsers() {
        String sql = "SELECT id, fullname, username, password, phone, role FROM users ORDER BY id";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi lấy danh sách users: " + e.getMessage(), e);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("fullname"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("phone"),
                rs.getString("role")
        );
    }
}
