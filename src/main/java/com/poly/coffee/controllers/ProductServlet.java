package com.poly.coffee.controllers;

import com.poly.coffee.services.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * =========================================================================
 * PRODUCT SERVLET CONTROLLER (/products, /products.html)
 * Chuẩn MVC: CRUD sản phẩm qua ProductService (MySQL) -> gắn attribute -> forward tới products.jsp.
 *
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public class ProductServlet extends HttpServlet {

    private static final String PRODUCTS_VIEW = "/WEB-INF/views/products.jsp";
    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("products", productService.getAllProducts());
        req.getRequestDispatcher(PRODUCTS_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = param(req, "action");

        if ("delete".equalsIgnoreCase(action)) {
            try {
                Long id = Long.parseLong(param(req, "id"));
                productService.deleteProduct(id);
                req.setAttribute("successMessage", "Xóa sản phẩm thành công!");
            } catch (Exception e) {
                req.setAttribute("errorMessage", e.getMessage());
            }
        } else {
            String name = param(req, "name");
            String priceRaw = param(req, "price");
            String quantityRaw = param(req, "quantity");
            String category = param(req, "category");

            try {
                double price = parseDoubleOrZero(priceRaw);
                int quantity = parseIntOrZero(quantityRaw);

                productService.addProduct(name, price, quantity, category);
                req.setAttribute("successMessage", "Thêm sản phẩm thành công!");
            } catch (IllegalArgumentException e) {
                req.setAttribute("errorMessage", e.getMessage());
            }
        }

        req.setAttribute("products", productService.getAllProducts());
        req.getRequestDispatcher(PRODUCTS_VIEW).forward(req, resp);
    }

    private double parseDoubleOrZero(String raw) {
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseIntOrZero(String raw) {
        try {
            return Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String param(HttpServletRequest req, String name) {
        String val = req.getParameter(name);
        return val != null ? val : "";
    }
}
