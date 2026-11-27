package com.poly.coffee.ui.tests;

import com.poly.coffee.services.AuthService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * =========================================================================
 * SELENIUM DEMO TRỰC TIẾP (KHÔNG DÙNG POM) - DỄ GIẢNG CHO SINH VIÊN
 * Minh họa tường minh từng bước:
 * 1. Mở URL Servlet (/register, /login)
 * 2. Tìm element bằng driver.findElement(By.id(...))
 * 3. Nhập liệu bằng .sendKeys(...)
 * 4. Bấm nút bằng .click()
 * 5. Lấy thông điệp từ JSP (do Servlet truyền lên) và Assert kết quả
 *
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
@Tag("ui")
public class AuthSeleniumDemoTest extends BaseUiTest {

    private final AuthService authService = new AuthService();

    @BeforeEach
    public void resetDatabase() {
        authService.clear();
    }

    @Test
    @DisplayName("DEMO_01: Đăng ký trực tiếp bằng driver.findElement + sendKeys + click")
    public void testRegisterDirect_Success() {
        // Bước 1: Mở trang Đăng ký (RegisterServlet -> register.jsp)
        driver.get(getPageUrl("/register"));

        // Bước 2: Tìm từng ô nhập liệu theo id và điền dữ liệu
        driver.findElement(By.id("fullname")).sendKeys("Trần Quang Bình");
        driver.findElement(By.id("username")).sendKeys("binhtq7");
        driver.findElement(By.id("password")).sendKeys("Pass@123");
        driver.findElement(By.id("confirmPassword")).sendKeys("Pass@123");
        driver.findElement(By.id("phone")).sendKeys("0901234567");

        // Bước 3: Tìm nút Đăng Ký và click
        WebElement btnRegister = driver.findElement(By.id("btn-register"));
        btnRegister.click();

        // Bước 4: Chờ RegisterServlet xử lý & forward lại register.jsp
        waitAfterSubmit(btnRegister, By.id("success-message"));

        // Bước 5: Lấy thông điệp trên trang và kiểm tra kết quả
        WebElement successBox = driver.findElement(By.id("success-message"));
        Assertions.assertTrue(successBox.isDisplayed(), "Thông báo thành công phải hiển thị");
        Assertions.assertEquals("Đăng ký tài khoản thành công!", successBox.getText());
        Assertions.assertEquals(1, authService.count(), "Tài khoản phải được lưu vào MySQL");
    }

    @Test
    @DisplayName("DEMO_02: Đăng nhập thành công trực tiếp bằng driver.findElement + sendKeys + click")
    public void testLoginDirect_Success() {
        // Chuẩn bị sẵn 1 tài khoản trong MySQL
        authService.register("Trần Quang Bình", "binhtq7", "Pass@123", "Pass@123", "0901234567");

        // Bước 1: Mở trang Đăng nhập (LoginServlet -> login.jsp)
        driver.get(getPageUrl("/login"));

        // Bước 2: Tìm ô username, password và nhập liệu trực tiếp
        driver.findElement(By.id("username")).sendKeys("binhtq7");
        driver.findElement(By.id("password")).sendKeys("Pass@123");

        // Bước 3: Tìm nút Đăng Nhập và click
        WebElement btnLogin = driver.findElement(By.id("btn-login"));
        btnLogin.click();

        // Bước 4: Chờ LoginServlet xác thực MySQL & forward lại login.jsp
        waitAfterSubmit(btnLogin, By.id("success-message"));

        // Bước 5: Kiểm tra thông điệp từ Controller và tự động chuyển sang /products
        WebElement successBox = driver.findElement(By.id("success-message"));
        Assertions.assertTrue(successBox.isDisplayed(), "Thông báo thành công phải hiển thị");
        Assertions.assertEquals("Đăng nhập thành công!", successBox.getText());

        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.urlContains("/products"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("/products"));
    }

    @Test
    @DisplayName("DEMO_03: Đăng nhập sai mật khẩu trực tiếp bằng driver.findElement")
    public void testLoginDirect_WrongPassword() {
        authService.register("Trần Quang Bình", "binhtq7", "Pass@123", "Pass@123", "0901234567");

        driver.get(getPageUrl("/login"));

        driver.findElement(By.id("username")).sendKeys("binhtq7");
        driver.findElement(By.id("password")).sendKeys("SaiMatKhau123");

        WebElement btnLogin = driver.findElement(By.id("btn-login"));
        btnLogin.click();

        waitAfterSubmit(btnLogin, By.id("error-message"));

        WebElement errorBox = driver.findElement(By.id("error-message"));
        Assertions.assertTrue(errorBox.isDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Tài khoản hoặc mật khẩu không chính xác!", errorBox.getText());
    }

    @Test
    @DisplayName("DEMO_04: Đăng ký lệch mật khẩu xác nhận trực tiếp bằng driver.findElement")
    public void testRegisterDirect_PasswordMismatch() {
        driver.get(getPageUrl("/register"));

        driver.findElement(By.id("fullname")).sendKeys("Nguyễn Văn A");
        driver.findElement(By.id("username")).sendKeys("nguyenvana");
        driver.findElement(By.id("password")).sendKeys("Pass@123");
        driver.findElement(By.id("confirmPassword")).sendKeys("Pass@khac");
        driver.findElement(By.id("phone")).sendKeys("0901234567");

        WebElement btnRegister = driver.findElement(By.id("btn-register"));
        btnRegister.click();

        waitAfterSubmit(btnRegister, By.id("error-message"));

        WebElement errorBox = driver.findElement(By.id("error-message"));
        Assertions.assertTrue(errorBox.isDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Mật khẩu xác nhận không khớp!", errorBox.getText());
    }

    /**
     * Chờ trang cũ nạp lại xong sau khi submit form POST và hộp thông báo hiển thị.
     */
    private void waitAfterSubmit(WebElement oldButton, By messageLocator) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        wait.until(d -> {
            try {
                oldButton.isEnabled();
                return false;
            } catch (Exception stale) {
                return true;
            }
        });
        wait.until(ExpectedConditions.visibilityOfElementLocated(messageLocator));
    }
}
