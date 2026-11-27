package com.poly.coffee.ui.tests;

import com.poly.coffee.services.AuthService;
import com.poly.coffee.ui.pages.LoginPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * =========================================================================
 * AUTOMATION TEST E2E CHO TRANG ĐĂNG NHẬP (SELENIUM -> LoginServlet -> MySQL)
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
@Tag("ui")
public class LoginUiTest extends BaseUiTest {

    private final AuthService authService = new AuthService();

    @BeforeEach
    public void prepareTestUser() {
        authService.clear();
        authService.register("Trần Quang Bình", "binhtq7", "Pass@123", "Pass@123", "0901234567");
    }

    @Test
    @Tag("smoke")
    @DisplayName("UI_LOG_01: Đăng nhập thành công với tài khoản đúng trong MySQL")
    public void testLogin_Success() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getPageUrl("/login"));

        loginPage.login("binhtq7", "Pass@123");

        loginPage.takeScreenshot("testLogin_Success");

        Assertions.assertTrue(loginPage.isSuccessMessageDisplayed(), "Thông báo thành công phải được hiển thị");
        Assertions.assertFalse(loginPage.isErrorMessageDisplayed(), "Thông báo lỗi không được hiển thị");
        Assertions.assertEquals("Đăng nhập thành công!", loginPage.getSuccessMessage());
    }

    @Test
    @DisplayName("UI_LOG_02: Báo lỗi khi sai mật khẩu")
    public void testLogin_WrongPassword_ShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getPageUrl("/login"));

        loginPage.login("binhtq7", "WrongPass@999");

        loginPage.takeScreenshot("testLogin_WrongPassword");

        Assertions.assertTrue(loginPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertFalse(loginPage.isSuccessMessageDisplayed(), "Thông báo thành công không được hiển thị");
        Assertions.assertEquals("Tài khoản hoặc mật khẩu không chính xác!", loginPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_LOG_03: Báo lỗi khi để trống tên đăng nhập")
    public void testLogin_EmptyUsername_ShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getPageUrl("/login"));

        loginPage.login("", "Pass@123");

        loginPage.takeScreenshot("testLogin_EmptyUsername");

        Assertions.assertTrue(loginPage.isErrorMessageDisplayed());
        Assertions.assertEquals("Vui lòng nhập tên đăng nhập!", loginPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_LOG_04: Báo lỗi khi để trống mật khẩu")
    public void testLogin_EmptyPassword_ShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getPageUrl("/login"));

        loginPage.login("binhtq7", "");

        loginPage.takeScreenshot("testLogin_EmptyPassword");

        Assertions.assertTrue(loginPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Vui lòng nhập mật khẩu!", loginPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_LOG_05: Báo lỗi khi tài khoản không tồn tại trong MySQL")
    public void testLogin_UnknownUser_ShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getPageUrl("/login"));

        loginPage.login("khongtontai99", "Pass@123");

        loginPage.takeScreenshot("testLogin_UnknownUser");

        Assertions.assertTrue(loginPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Tài khoản hoặc mật khẩu không chính xác!", loginPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_LOG_06: Đăng nhập thành công với username viết hoa và tự động chuyển trang /products")
    public void testLogin_CaseInsensitiveUsername_RedirectsToProducts() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getPageUrl("/login"));

        loginPage.login("BINHTQ7", "Pass@123");

        Assertions.assertTrue(loginPage.isSuccessMessageDisplayed(), "Thông báo thành công phải hiển thị");
        Assertions.assertEquals("Đăng nhập thành công!", loginPage.getSuccessMessage());
        Assertions.assertTrue(loginPage.waitForRedirectTo("/products"), "Phải chuyển hướng sang /products");
        loginPage.takeScreenshot("testLogin_RedirectProducts");
    }
}
