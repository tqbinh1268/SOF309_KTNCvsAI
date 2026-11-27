package com.poly.coffee.services;

import com.poly.coffee.config.DatabaseConfig;
import com.poly.coffee.models.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * =========================================================================
 * DỊCH VỤ QUẢN LÝ SẢN PHẨM (ProductService) - KẾT NỐI MYSQL QUA JDBC
 * Phục vụ kiểm thử CRUD sản phẩm (Thêm, Sửa, Xóa, Tìm kiếm) trên bảng products.
 * 
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public class ProductService {

    /**
     * Thêm mới sản phẩm (Create).
     */
    public Product addProduct(String name, double price, int quantity, String category) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống!");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Giá sản phẩm phải lớn hơn 0!");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không được âm!");
        }

        String cleanName = name.trim();
        String cleanCategory = category != null ? category.trim() : "Khác";
        String sql = "INSERT INTO products (name, price, quantity, category) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, cleanName);
            stmt.setDouble(2, price);
            stmt.setInt(3, quantity);
            stmt.setString(4, cleanCategory);
            stmt.executeUpdate();

            long generatedId = 0;
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    generatedId = keys.getLong(1);
                }
            }
            return new Product(generatedId, cleanName, price, quantity, cleanCategory);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi thêm sản phẩm: " + e.getMessage(), e);
        }
    }

    /**
     * Cập nhật thông tin sản phẩm (Update).
     */
    public Product updateProduct(Long id, String name, double price, int quantity, String category) {
        Product existing = findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + id);
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên sản phẩm không được để trống!");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Giá sản phẩm phải lớn hơn 0!");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Số lượng tồn kho không được âm!");
        }

        String cleanName = name.trim();
        String cleanCategory = category != null ? category.trim() : existing.getCategory();
        String sql = "UPDATE products SET name = ?, price = ?, quantity = ?, category = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cleanName);
            stmt.setDouble(2, price);
            stmt.setInt(3, quantity);
            stmt.setString(4, cleanCategory);
            stmt.setLong(5, id);
            stmt.executeUpdate();

            existing.setName(cleanName);
            existing.setPrice(price);
            existing.setQuantity(quantity);
            existing.setCategory(cleanCategory);
            return existing;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi cập nhật sản phẩm: " + e.getMessage(), e);
        }
    }

    /**
     * Xóa sản phẩm theo ID (Delete).
     */
    public boolean deleteProduct(Long id) {
        Product existing = findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + id);
        }

        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi xóa sản phẩm: " + e.getMessage(), e);
        }
    }

    /**
     * Tìm sản phẩm theo ID (Read).
     */
    public Product findById(Long id) {
        if (id == null) return null;

        String sql = "SELECT id, name, price, quantity, category FROM products WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi tìm sản phẩm: " + e.getMessage(), e);
        }
    }

    /**
     * Lấy toàn bộ danh sách sản phẩm.
     */
    public List<Product> getAllProducts() {
        String sql = "SELECT id, name, price, quantity, category FROM products ORDER BY id";
        List<Product> list = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi lấy danh sách sản phẩm: " + e.getMessage(), e);
        }
    }

    /**
     * Tính thành tiền của một sản phẩm theo ID.
     */
    public double getTotalPrice(Long id) {
        Product existing = findById(id);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy sản phẩm với ID: " + id);
        }
        return existing.getTotalPrice();
    }

    /**
     * Tính tổng thành tiền của toàn bộ sản phẩm trong danh sách.
     */
    public double getTotalPrice() {
        String sql = "SELECT COALESCE(SUM(price * quantity), 0) FROM products";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi tính tổng thành tiền: " + e.getMessage(), e);
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM products";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi đếm sản phẩm: " + e.getMessage(), e);
        }
    }

    public void clear() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("TRUNCATE TABLE products");
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cơ sở dữ liệu khi xóa bảng products: " + e.getMessage(), e);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getDouble("price"),
                rs.getInt("quantity"),
                rs.getString("category")
        );
    }
}
