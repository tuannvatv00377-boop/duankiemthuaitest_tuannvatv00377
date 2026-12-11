package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM — Luồng Đăng ký (/register)")
class RegisterSeleniumTest extends BaseSeleniumSupport {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công với dữ liệu động và đăng nhập được ngay")
    void tcSe01_registerNewUserSuccessAndLogin() {
        String username = uniqueUsername();
        String email = username + "@library.local";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass1234", "Pass1234");

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.hasSuccessMessage(), "Phải hiển thị #success-msg sau khi đăng ký thành công");
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký thành công"));
        logStepWithScreenshot("Đăng ký thành công user: " + username, "TC_SE_01_registered");

        loginPage.login(username, "Pass1234");
        BooksPage booksPage = new BooksPage(driver);
        assertTrue(booksPage.isAtBooksPage(), "Tài khoản mới đăng ký phải đăng nhập vào được /books");
        assertTrue(booksPage.getWelcomeText().contains(username));
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi xác nhận mật khẩu không khớp — hiển thị lỗi và giữ lại username/email")
    void tcSe02_registerPasswordMismatchShowsErrorAndKeepsFormValues() {
        String username = uniqueUsername();
        String email = username + "@library.local";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass1234", "Mismatch999");

        assertTrue(registerPage.isAtRegisterPage(), "Khi lỗi phải ở lại trang đăng ký");
        assertTrue(registerPage.getErrorMessage().contains("không khớp"),
                "Phải hiển thị thông báo xác nhận mật khẩu không khớp");
        assertEquals(username, registerPage.getUsernameValue(), "Phải giữ lại username đã nhập");
        assertEquals(email, registerPage.getEmailValue(), "Phải giữ lại email đã nhập");
    }
}
