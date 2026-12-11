package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM — Luồng Đăng nhập & Bảo vệ phiên (/login, /logout)")
class LoginSeleniumTest extends BaseSeleniumSupport {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin và đăng xuất về trang /login")
    void tcSe03_loginSuccessAndLogout() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");

        BooksPage booksPage = new BooksPage(driver);
        assertTrue(booksPage.isAtBooksPage(), "Đăng nhập hợp lệ phải chuyển hướng tới /books");
        assertEquals("Xin chào, admin", booksPage.getWelcomeText());
        logStepWithScreenshot("Đăng nhập thành công vào trang Quản lý sách", "TC_SE_03_logged_in");

        LoginPage afterLogout = booksPage.clickLogout();
        assertTrue(afterLogout.isAtLoginPage(), "Bấm #btn-logout phải quay về /login");
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại với tài khoản bị khóa (locked) hiển thị đúng thông báo lỗi")
    void tcSe04_loginLockedAccountDisplaysError() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("locked", "Locked123");

        assertTrue(loginPage.isAtLoginPage(), "Tài khoản bị khóa không được vào /books");
        assertEquals("Tài khoản đã bị khóa", loginPage.getErrorMessage());
    }

    @Test
    @DisplayName("TC_SE_05: Chưa đăng nhập truy cập trực tiếp /books bị tự động chuyển hướng về /login")
    void tcSe05_unauthenticatedAccessToBooksRedirectsToLogin() {
        driver.get(baseUrl + "/books");
        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.isAtLoginPage(), "Truy cập GET /books khi chưa đăng nhập phải redirect về /login");
    }
}
