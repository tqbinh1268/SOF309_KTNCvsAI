package com.poly.coffee.controllers;

import com.poly.coffee.models.User;
import com.poly.coffee.services.AuthService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * =========================================================================
 * LOGIN SERVLET CONTROLLER (/login, /login.html)
 * Chuẩn MVC: xác thực qua AuthService (MySQL) -> gắn attribute -> forward tới login.jsp.
 *
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public class LoginServlet extends HttpServlet {

    private static final String LOGIN_VIEW = "/WEB-INF/views/login.jsp";
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(LOGIN_VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = param(req, "username");
        String password = param(req, "password");

        req.setAttribute("username", username);

        try {
            User user = authService.login(username, password);
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", user);

            req.setAttribute("successMessage", "Đăng nhập thành công!");
            req.setAttribute("redirectToProducts", true);
        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", e.getMessage());
        }

        req.getRequestDispatcher(LOGIN_VIEW).forward(req, resp);
    }

    private String param(HttpServletRequest req, String name) {
        String val = req.getParameter(name);
        return val != null ? val : "";
    }
}
