package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM — Luồng Quản lý Sách CRUD & Tìm kiếm (/books)")
class BooksCrudSeleniumTest extends BaseSeleniumSupport {

    private BooksPage booksPage;

    @BeforeEach
    void loginBeforeBookTests() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");
        booksPage = new BooksPage(driver);
        assertTrue(booksPage.isAtBooksPage());
    }

    @Test
    @DisplayName("TC_SE_06: Thêm sách mới thành công với mã động BK-<6 số> hiển thị #success-msg và xuất hiện trong bảng")
    void tcSe06_createNewBookSuccess() {
        String code = uniqueBookCode();
        String title = "AI Testing Guide " + code;

        booksPage.fillAndSaveBook(code, title, "35000", "15", "Testing");

        assertTrue(booksPage.hasSuccessMessage(), "Phải hiển thị #success-msg sau khi thêm sách");
        assertEquals("Thêm sách mới thành công", booksPage.getSuccessMessage());
        assertTrue(booksPage.isBookPresentByCode(code), "Sách mới phải xuất hiện trong #book-table");
        assertEquals(title, booksPage.getBookTitleByCode(code));
        logStepWithScreenshot("Đã thêm sách mới mã " + code, "TC_SE_06_created");
    }

    @Test
    @DisplayName("TC_SE_07: Tìm kiếm sách theo mã sách / từ khóa lọc đúng danh sách và tìm rỗng hiển thị lại toàn bộ")
    void tcSe07_searchBooksByKeywordAndReset() {
        String code = uniqueBookCode();
        booksPage.fillAndSaveBook(code, "Unique Search Book " + code, "19000", "4", "Research");
        assertTrue(booksPage.isBookPresentByCode(code));

        booksPage.search(code);
        assertEquals(1, booksPage.getDisplayedBookCount(), "Tìm theo mã duy nhất phải trả về đúng 1 dòng");
        assertTrue(booksPage.isBookPresentByCode(code));
        logStepWithScreenshot("Kết quả tìm kiếm theo mã " + code, "TC_SE_07_search");

        booksPage.search("");
        assertTrue(booksPage.getDisplayedBookCount() >= 5, "Tìm kiếm rỗng phải trả về toàn bộ danh sách sách");
    }

    @Test
    @DisplayName("TC_SE_08: [BR-BOOK-04] Cập nhật sách qua nút #btn-edit-{id} phải cập nhật bản ghi và hiển thị #success-msg")
    void tcSe08_updateBookViaEditButtonMustUpdateExistingRecord() {
        String code = uniqueBookCode();
        booksPage.fillAndSaveBook(code, "Initial Title " + code, "20000", "5", "Software");
        assertTrue(booksPage.isBookPresentByCode(code));

        // Bấm #btn-edit-{id} để nạp dữ liệu (bao gồm #book-id) lên form
        booksPage.clickEditBookByCode(code);
        assertFalse(booksPage.getHiddenBookIdValue().isEmpty(), "#book-id phải được nạp ID của sách cần sửa");
        logStepWithScreenshot("Form sau khi bấm nút Sửa cho sách " + code, "TC_SE_08_edit_form");

        // Chỉnh sửa tên sách, giữ nguyên mã sách rồi bấm #btn-save
        String updatedTitle = "Updated Title " + code;
        booksPage.fillAndSaveBook(code, updatedTitle, "28000", "9", "Software");

        // Theo BR-BOOK-04: phải cập nhật đúng bản ghi có id đó và hiển thị #success-msg
        assertTrue(booksPage.hasSuccessMessage(),
                "Cập nhật sách phải hiển thị #success-msg thay vì báo lỗi: "
                        + (booksPage.hasErrorMessage() ? booksPage.getErrorMessage() : "none"));
        assertEquals("Cập nhật sách thành công", booksPage.getSuccessMessage());
        assertEquals(updatedTitle, booksPage.getBookTitleByCode(code));
    }

    @Test
    @DisplayName("TC_SE_09: Xóa sách qua nút #btn-delete-{id} hiển thị #success-msg và xóa dòng khỏi #book-table")
    void tcSe09_deleteBookRemovesRowFromTable() {
        String code = uniqueBookCode();
        booksPage.fillAndSaveBook(code, "Temp Delete Book " + code, "12000", "2", "Temp");
        assertTrue(booksPage.isBookPresentByCode(code));

        booksPage.clickDeleteBookByCode(code);

        assertTrue(booksPage.hasSuccessMessage(), "Xóa sách phải hiển thị #success-msg");
        assertEquals("Đã xóa sách thành công", booksPage.getSuccessMessage());
        assertFalse(booksPage.isBookPresentByCode(code), "Sách đã xóa không còn trong #book-table");
    }
}
