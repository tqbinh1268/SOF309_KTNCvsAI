package com.poly.coffee.controllers;

import com.poly.coffee.services.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * =========================================================================
 * REGISTER SERVLET CONTROLLER (/register, /register.html)
 * Chuẩn MVC: lưu tài khoản qua AuthService (MySQL) -> gắn attribute -> forward tới register.jsp.
 *
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public class RegisterServlet extends HttpServlet {

    private static final String REGISTER_VIEW = "/WEB-INF/views/register.jsp";
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(REGISTER_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String fullname = param(req, "fullname");
        String username = param(req, "username");
        String password = param(req, "password");
        String confirmPassword = param(req, "confirmPassword");
        String phone = param(req, "phone");

        try {
            authService.register(fullname, username, password, confirmPassword, phone);
            req.setAttribute("successMessage", "Đăng ký tài khoản thành công!");
        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.setAttribute("fullname", fullname);
            req.setAttribute("username", username);
            req.setAttribute("phone", phone);
        }

        req.getRequestDispatcher(REGISTER_VIEW).forward(req, resp);
    }

    private String param(HttpServletRequest req, String name) {
        String val = req.getParameter(name);
        return val != null ? val : "";
    }
}
