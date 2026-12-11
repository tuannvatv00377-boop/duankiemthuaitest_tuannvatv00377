package com.demo.junit;

import com.demo.model.Book;
import com.demo.repository.DataStore;
import com.demo.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("JUnit 5 — Kiểm thử BookService (BR-BOOK-02..03)")
class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bookService = new BookService(DataStore.getInstance());
    }

    @Test
    @DisplayName("TC_JU_07: Tạo sách mới thành công tại các giá trị biên hợp lệ và tự động chuẩn hóa mã in hoa")
    void tcJu07_createBookAtValidBoundaries() {
        // Biên dưới: code 3 ký tự, title 2 ký tự, price > 0, copies = 0, category 2 ký tự
        Book minBook = bookService.create("  b-1  ", "AI", 0.01, 0, "IT");
        assertNotNull(minBook);
        assertEquals("B-1", minBook.getCode(), "Mã sách phải được trim và toUpperCase");
        assertEquals(0, minBook.getCopies());

        // Biên trên: code 15 ký tự, title 100 ký tự, price = 1_000_000, copies = 1_000, category 50 ký tự
        String code15 = "BK-123456789012";
        String title100 = "T".repeat(100);
        String cat50 = "C".repeat(50);
        Book maxBook = bookService.create(code15, title100, 1_000_000.0, 1_000, cat50);
        assertNotNull(maxBook);
        assertEquals(code15, maxBook.getCode());
        assertEquals(1_000_000.0, maxBook.getPrice());
        assertEquals(1_000, maxBook.getCopies());
    }

    @ParameterizedTest(name = "{5}")
    @CsvSource(nullValues = "NULL", value = {
            "NULL, Clean Arch, 15000, 5, Architecture, Code là null",
            "AB, Clean Arch, 15000, 5, Architecture, Code dưới biên (< 3 ký tự)",
            "BK-1234567890123, Clean Arch, 15000, 5, Architecture, Code vượt biên (> 15 ký tự)",
            "BK_006, Clean Arch, 15000, 5, Architecture, Code chứa ký tự gạch dưới không hợp lệ",
            "bk-001, Clean Arch, 15000, 5, Architecture, Code trùng sách đã tồn tại (không phân biệt hoa/thường)",
            "BK-101, A, 15000, 5, Architecture, Title dưới biên (< 2 ký tự)",
            "BK-102, Clean Arch, 0, 5, Architecture, Price bằng 0 (không hợp lệ)",
            "BK-103, Clean Arch, -100, 5, Architecture, Price âm",
            "BK-104, Clean Arch, 1000000.01, 5, Architecture, Price vượt biên (> 1_000_000)",
            "BK-105, Clean Arch, 15000, -1, Architecture, Copies âm (< 0)",
            "BK-106, Clean Arch, 15000, 1001, Architecture, Copies vượt biên (> 1_000)",
            "BK-107, Clean Arch, 15000, 5, X, Category dưới biên (< 2 ký tự)"
    })
    @DisplayName("TC_JU_08: Tạo sách thất bại khi vi phạm biên hoặc trùng mã ném IllegalArgumentException")
    void tcJu08_createBookInvalidBoundariesThrowsException(
            String code, String title, double price, int copies, String category, String reason) {
        assertThrows(
                IllegalArgumentException.class,
                () -> bookService.create(code, title, price, copies, category),
                "Phải ném IllegalArgumentException khi: " + reason
        );
    }

    @Test
    @DisplayName("TC_JU_09: Cập nhật sách thành công khi ID tồn tại và ném ngoại lệ khi ID không tồn tại hoặc trùng mã sách khác")
    void tcJu09_updateBookValidAndInvalidCases() {
        Book updated = bookService.update(1, "bk-001-new", "Clean Code 2nd", 25000.0, 12, "Software");
        assertEquals(1, updated.getId());
        assertEquals("BK-001-NEW", updated.getCode());
        assertEquals("Clean Code 2nd", updated.getTitle());

        // ID không tồn tại
        assertThrows(IllegalArgumentException.class,
                () -> bookService.update(999, "BK-999", "Unknown", 10000.0, 1, "General"));

        // Trùng mã với sách khác (BK-002 có id = 2)
        assertThrows(IllegalArgumentException.class,
                () -> bookService.update(1, "bk-002", "Duplicate Code", 10000.0, 1, "General"));
    }

    @Test
    @DisplayName("TC_JU_10: Xóa sách với Mockito DataStore — thành công khi tồn tại và ném ngoại lệ khi ID không tồn tại")
    void tcJu10_deleteBookWithMockitoVerification() {
        DataStore mockStore = Mockito.mock(DataStore.class);
        BookService isolatedService = new BookService(mockStore);

        when(mockStore.deleteBook(1)).thenReturn(true);
        when(mockStore.deleteBook(999)).thenReturn(false);

        assertDoesNotThrow(() -> isolatedService.delete(1));
        assertThrows(IllegalArgumentException.class, () -> isolatedService.delete(999));

        verify(mockStore, times(1)).deleteBook(1);
        verify(mockStore, times(1)).deleteBook(999);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("TC_JU_11: Tìm kiếm sách khi keyword null hoặc rỗng trả về toàn bộ danh sách 5 đầu sách mẫu")
    void tcJu11_searchWithNullOrBlankKeywordReturnsAllBooks(String keyword) {
        List<Book> result = bookService.search(keyword);
        assertEquals(5, result.size(), "Keyword rỗng/null phải trả về đủ 5 sách mẫu");
    }

    @Test
    @DisplayName("TC_JU_12: Tìm kiếm sách không phân biệt hoa/thường theo code, title, category và keyword không khớp")
    void tcJu12_searchCaseInsensitiveByCodeTitleCategory() {
        assertEquals(1, bookService.search("bk-004").size(), "Tìm theo code không phân biệt hoa/thường");
        assertEquals(1, bookService.search("clean").size(), "Tìm theo title không phân biệt hoa/thường");
        assertEquals(2, bookService.search("SOFTWARE ENGINEERING").size(), "Tìm theo category khớp 2 sách");
        assertTrue(bookService.search("non_existent_keyword_xyz").isEmpty(), "Từ khóa không khớp trả về rỗng");
    }
}
