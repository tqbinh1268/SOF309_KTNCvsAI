package com.poly.coffee.ui.tests;

import com.poly.coffee.services.AuthService;
import com.poly.coffee.ui.pages.LoginPage;
import com.poly.coffee.ui.pages.RegisterPage;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * =========================================================================
 * AUTOMATION TEST E2E CHO TRANG ĐĂNG KÝ (SELENIUM -> RegisterServlet -> MySQL)
 * Ánh xạ tới endpoint: /register thông qua RegisterPage
 * Giảng viên: ThS. Trần Quang Bình (Thầy Mười Giáo - OMG)
 * =========================================================================
 */
@Tag("ui")
public class RegisterUiTest extends BaseUiTest {

    private final AuthService authService = new AuthService();

    @BeforeEach
    public void cleanUsersTable() {
        authService.clear();
    }

    @Test
    @Tag("smoke")
    @DisplayName("UI_REG_01: Đăng ký tài khoản thành công và lưu thật vào bảng users (MySQL)")
    public void testRegister_Success() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));

        registerPage.register("Trần Quang Bình", "binhtq7", "Pass@123", "Pass@123", "0901234567");

        registerPage.takeScreenshot("testRegister_Success");

        Assertions.assertTrue(registerPage.isSuccessMessageDisplayed(), "Thông báo đăng ký thành công phải hiển thị");
        Assertions.assertFalse(registerPage.isErrorMessageDisplayed(), "Thông báo lỗi không được hiển thị");
        Assertions.assertEquals("Đăng ký tài khoản thành công!", registerPage.getSuccessMessage());
        Assertions.assertEquals(1, authService.count(), "Tài khoản mới phải được lưu vào MySQL");
    }

    @Test
    @DisplayName("UI_REG_02: Báo lỗi khi để trống Họ và tên")
    public void testRegister_EmptyFullname_ShowsError() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));

        registerPage.register("", "binhtq7", "Pass@123", "Pass@123", "0901234567");

        registerPage.takeScreenshot("testRegister_EmptyFullname");

        Assertions.assertTrue(registerPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Vui lòng nhập họ và tên!", registerPage.getErrorMessage());
        Assertions.assertEquals(0, authService.count());
    }

    @Test
    @DisplayName("UI_REG_03: Báo lỗi khi để trống Tên đăng nhập")
    public void testRegister_EmptyUsername_ShowsError() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));

        registerPage.register("Trần Quang Bình", "   ", "Pass@123", "Pass@123", "0901234567");

        registerPage.takeScreenshot("testRegister_EmptyUsername");

        Assertions.assertTrue(registerPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Vui lòng nhập tên đăng nhập!", registerPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_REG_04: Báo lỗi khi mật khẩu dưới 6 ký tự")
    public void testRegister_ShortPassword_ShowsError() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));

        registerPage.register("Trần Quang Bình", "binhtq7", "12345", "12345", "0901234567");

        registerPage.takeScreenshot("testRegister_ShortPassword");

        Assertions.assertTrue(registerPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Mật khẩu phải từ 6 ký tự trở lên!", registerPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_REG_05: Báo lỗi khi mật khẩu xác nhận không khớp")
    public void testRegister_PasswordMismatch_ShowsError() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));

        registerPage.register("Trần Quang Bình", "binhtq7", "Pass@123", "Pass@999", "0901234567");

        registerPage.takeScreenshot("testRegister_PasswordMismatch");

        Assertions.assertTrue(registerPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals("Mật khẩu xác nhận không khớp!", registerPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_REG_06: Báo lỗi khi số điện thoại không hợp lệ")
    public void testRegister_InvalidPhone_ShowsError() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));

        registerPage.register("Trần Quang Bình", "binhtq7", "Pass@123", "Pass@123", "090123");

        registerPage.takeScreenshot("testRegister_InvalidPhone");

        Assertions.assertTrue(registerPage.isErrorMessageDisplayed(), "Thông báo lỗi phải hiển thị");
        Assertions.assertEquals(
                "Số điện thoại không hợp lệ! (Phải đủ 10 số và bắt đầu bằng số 0)",
                registerPage.getErrorMessage()
        );
    }

    @ParameterizedTest(name = "UI_REG_DDT[{index}] - {0}")
    @CsvSource({
            "'Mật khẩu rỗng', 'Nguyễn Văn A', 'user01', '', '', '0901234567', 'Vui lòng nhập mật khẩu!'",
            "'SĐT không bắt đầu bằng 0', 'Nguyễn Văn A', 'user01', 'Pass@123', 'Pass@123', '1901234567', 'Số điện thoại không hợp lệ! (Phải đủ 10 số và bắt đầu bằng số 0)'",
            "'SĐT 11 chữ số', 'Nguyễn Văn A', 'user01', 'Pass@123', 'Pass@123', '09012345678', 'Số điện thoại không hợp lệ! (Phải đủ 10 số và bắt đầu bằng số 0)'"
    })
    @DisplayName("UI_REG_07: DDT kiểm tra các ca biên không hợp lệ trên form đăng ký")
    public void testRegister_BoundaryInvalidData_ShowsError(
            String caseName, String fullname, String username,
            String password, String confirmPassword, String phone, String expectedError) {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));

        registerPage.register(fullname, username, password, confirmPassword, phone);

        Assertions.assertTrue(registerPage.isErrorMessageDisplayed(), "Ca '" + caseName + "' phải hiển thị lỗi");
        Assertions.assertFalse(registerPage.isSuccessMessageDisplayed(), "Ca '" + caseName + "' không được báo thành công");
        Assertions.assertEquals(expectedError, registerPage.getErrorMessage());
    }

    @Test
    @DisplayName("UI_REG_08: Báo lỗi khi đăng ký trùng tên đăng nhập đã tồn tại trong MySQL")
    public void testRegister_DuplicateUsername_ShowsError() {
        authService.register("Trần Quang Bình", "binhtq7", "Pass@123", "Pass@123", "0901234567");

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));
        registerPage.register("Người Dùng Mới", "BINHTQ7", "NewPass@123", "NewPass@123", "0987654321");

        registerPage.takeScreenshot("testRegister_DuplicateUsername");

        Assertions.assertTrue(registerPage.isErrorMessageDisplayed(), "Phải báo lỗi trùng tên đăng nhập");
        Assertions.assertTrue(registerPage.getErrorMessage().contains("đã tồn tại"));
        Assertions.assertEquals(1, authService.count(), "Không được chèn bản ghi trùng vào MySQL");
    }

    @Test
    @Tag("smoke")
    @DisplayName("UI_E2E_01: Luồng End-to-End Đăng ký -> Lưu MySQL -> Đăng nhập thành công -> Chuyển /products")
    public void testEndToEnd_RegisterThenLogin_Success() {
        // 1. Đăng ký tài khoản mới qua RegisterServlet
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(getPageUrl("/register"));
        registerPage.register("Sinh Viên Poly", "svpoly01", "Poly@2026", "Poly@2026", "0912345678");
        Assertions.assertTrue(registerPage.isSuccessMessageDisplayed());
        Assertions.assertEquals(1, authService.count());

        // 2. Đăng nhập ngay bằng chính tài khoản vừa lưu trong MySQL qua LoginServlet
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(getPageUrl("/login"));
        loginPage.login("svpoly01", "Poly@2026");

        Assertions.assertTrue(loginPage.isSuccessMessageDisplayed());
        Assertions.assertEquals("Đăng nhập thành công!", loginPage.getSuccessMessage());
        Assertions.assertTrue(loginPage.waitForRedirectTo("/products"), "Phải chuyển hướng sang /products sau khi đăng nhập");
        loginPage.takeScreenshot("testEndToEnd_RegisterThenLogin");
    }
}
