package com.poly.coffee.ui.tests;

import com.poly.coffee.web.PolyCoffeeServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * =========================================================================
 * BASE UI TEST - KHỞI TẠO EMBEDDED TOMCAT SERVLET + CHROME WEBDRIVER
 * Tự động bật PolyCoffeeServer trên port trống (localhost) để Selenium
 * kiểm thử End-to-End thật qua Servlet Controller -> Service -> MySQL.
 * Hỗ trợ chế độ Headless cho CI/CD GitHub Actions.
 *
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
public abstract class BaseUiTest {

    private static PolyCoffeeServer server;
    protected WebDriver driver;
    protected boolean headless;

    @BeforeAll
    public static synchronized void startServerIfNeeded() throws Exception {
        if (server == null) {
            server = new PolyCoffeeServer();
            server.start(0); // Chọn port trống tự động
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                if (server != null) {
                    server.stop();
                }
            }));
        }
    }

    @BeforeEach
    public void setUp() {
        // Mặc định MỞ CỬA SỔ CHROME khi chạy cục bộ để demo.
        // Tự động chạy ngầm (--headless=new) trên CI/CD (CI=true) hoặc khi truyền -Dheadless=true.
        this.headless = "true".equalsIgnoreCase(System.getProperty("headless"))
                || "true".equalsIgnoreCase(System.getenv("CI"));

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--disable-gpu");
        } else {
            options.addArguments("--window-size=1100,800");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--remote-allow-origins=*");

        this.driver = new ChromeDriver(options);
    }

    @AfterEach
    public void tearDown() {
        if (!headless) {
            // Dừng ngắn để quan sát kết quả trên màn hình trước khi đóng Chrome
            long delayMs = Long.parseLong(System.getProperty("demoPauseMs", "800"));
            if (delayMs > 0) {
                try {
                    Thread.sleep(delayMs);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        if (driver != null) {
            driver.quit();
        }
    }

    /**
     * Lấy URL HTTP thực của Servlet trên Embedded Tomcat (ví dụ: http://localhost:xxxx/login).
     */
    protected String getPageUrl(String path) {
        String normalized = path.startsWith("/") ? path : "/" + path;
        return server.getBaseUrl() + normalized;
    }
}
