package com.poly.coffee.web;

import com.poly.coffee.controllers.LoginServlet;
import com.poly.coffee.controllers.ProductServlet;
import com.poly.coffee.controllers.RegisterServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.startup.Tomcat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * =========================================================================
 * EMBEDDED TOMCAT SERVER (PolyCoffeeServer) - HỖ TRỢ SERVLET + JSP + JSTL
 * Khởi chạy các Servlet Controller (Register, Login, Product) forward tới JSP
 * trong src/main/webapp/WEB-INF/views/ và kết nối MySQL.
 * - Chạy thực tế: main() mở tại http://localhost:8080/login
 * - Chạy Selenium E2E Test: start(0) tự chọn port trống trên localhost.
 *
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public class PolyCoffeeServer {

    private Tomcat tomcat;
    private int port;

    public void start(int requestedPort) throws LifecycleException, IOException {
        tomcat = new Tomcat();
        tomcat.setPort(requestedPort);
        tomcat.getConnector(); // Khởi tạo HTTP connector mặc định

        File baseDir = Files.createTempDirectory("poly-coffee-tomcat").toFile();
        baseDir.deleteOnExit();
        tomcat.setBaseDir(baseDir.getAbsolutePath());

        File webappDir = new File("src/main/webapp").getAbsoluteFile();
        Context ctx = tomcat.addWebapp("", webappDir.getAbsolutePath());
        ctx.setParentClassLoader(PolyCoffeeServer.class.getClassLoader());

        // Trang chủ chuyển hướng sang /login
        Tomcat.addServlet(ctx, "HomeServlet", new HttpServlet() {
            @Override
            protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
                resp.sendRedirect("/login");
            }
        });
        ctx.addServletMappingDecoded("", "HomeServlet");

        // RegisterServlet -> /WEB-INF/views/register.jsp
        Tomcat.addServlet(ctx, "RegisterServlet", new RegisterServlet());
        ctx.addServletMappingDecoded("/register", "RegisterServlet");
        ctx.addServletMappingDecoded("/register.html", "RegisterServlet");

        // LoginServlet -> /WEB-INF/views/login.jsp
        Tomcat.addServlet(ctx, "LoginServlet", new LoginServlet());
        ctx.addServletMappingDecoded("/login", "LoginServlet");
        ctx.addServletMappingDecoded("/login.html", "LoginServlet");

        // ProductServlet -> /WEB-INF/views/products.jsp
        Tomcat.addServlet(ctx, "ProductServlet", new ProductServlet());
        ctx.addServletMappingDecoded("/products", "ProductServlet");
        ctx.addServletMappingDecoded("/products.html", "ProductServlet");

        tomcat.start();
        this.port = tomcat.getConnector().getLocalPort();
    }

    public void stop() {
        if (tomcat != null) {
            try {
                tomcat.stop();
                tomcat.destroy();
            } catch (LifecycleException ignored) {
            }
            tomcat = null;
        }
    }

    public int getPort() {
        return port;
    }

    public String getBaseUrl() {
        return "http://localhost:" + port;
    }

    public static void main(String[] args) throws Exception {
        int port = 8080;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        PolyCoffeeServer server = new PolyCoffeeServer();
        server.start(port);
        System.out.println("====================================================");
        System.out.println("Poly Coffee Server (Servlet + JSP) đang chạy tại: " + server.getBaseUrl());
        System.out.println("  - Đăng nhập : " + server.getBaseUrl() + "/login");
        System.out.println("  - Đăng ký   : " + server.getBaseUrl() + "/register");
        System.out.println("  - Sản phẩm  : " + server.getBaseUrl() + "/products");
        System.out.println("====================================================");
        server.tomcat.getServer().await();
    }
}
