package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 — Kiểm thử AuthService (BR-AUTH-01..03)")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService(DataStore.getInstance());
    }

    @ParameterizedTest(name = "username={0} -> expectedRole={2}")
    @CsvSource({
            "admin, Admin123, ADMIN",
            "ADMIN, Admin123, ADMIN",
            "'  student  ', Student123, USER"
    })
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản active (không phân biệt hoa/thường username)")
    void tcJu01_loginSuccessWithValidActiveUser(String username, String password, String expectedRole) {
        User user = authService.login(username, password);

        assertNotNull(user, "Đăng nhập hợp lệ phải trả về đối tượng User");
        assertEquals(expectedRole, user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest(name = "username={0}, password={1}")
    @CsvSource(nullValues = "NULL", value = {
            "NULL, Admin123",
            "'   ', Admin123",
            "admin, NULL",
            "admin, ''",
            "unknown_user, Admin123",
            "admin, admin123",
            "admin, WrongPass99"
    })
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi input null/rỗng, user không tồn tại hoặc sai mật khẩu")
    void tcJu02_loginReturnsNullForInvalidCredentials(String username, String password) {
        User result = authService.login(username, password);
        assertNull(result, "Đăng nhập sai hoặc thiếu thông tin phải trả về null");
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void tcJu03_loginLockedUserThrowsIllegalStateException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @Test
    @DisplayName("TC_JU_04: Kiểm tra chính sách mật khẩu isValidPassword tại các giá trị biên (6..32 ký tự)")
    void tcJu04_isValidPasswordBoundaryAndEquivalence() {
        // Biên dưới hợp lệ (6 ký tự) và biên trên hợp lệ (32 ký tự)
        assertTrue(authService.isValidPassword("Abc123"), "Biên dưới 6 ký tự hợp lệ");
        assertTrue(authService.isValidPassword("A1" + "b".repeat(30)), "Biên trên 32 ký tự hợp lệ");

        // Ngoài biên độ dài (5 ký tự, 33 ký tự) và null
        assertFalse(authService.isValidPassword(null), "Password null không hợp lệ");
        assertFalse(authService.isValidPassword("Ab123"), "Biên 5 ký tự (< 6) không hợp lệ");
        assertFalse(authService.isValidPassword("A1" + "b".repeat(31)), "Biên 33 ký tự (> 32) không hợp lệ");

        // Thiếu chữ cái, thiếu chữ số, chứa khoảng trắng
        assertFalse(authService.isValidPassword("1234567"), "Chỉ có chữ số không hợp lệ");
        assertFalse(authService.isValidPassword("abcdefg"), "Chỉ có chữ cái không hợp lệ");
        assertFalse(authService.isValidPassword("Abc 123"), "Chứa khoảng trắng không hợp lệ");
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản mới thành công tại biên hợp lệ (username 3 ký tự, password 6 ký tự)")
    void tcJu05_registerSuccessCreatesActiveUserRole() {
        User created = authService.register("  u_1  ", "  new_user@library.local  ", "Abc123", "Abc123");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("u_1", created.getUsername());
        assertEquals("new_user@library.local", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertNotNull(authService.login("u_1", "Abc123"));
    }

    @ParameterizedTest(name = "{4}: username={0}, email={1}")
    @CsvSource(nullValues = "NULL", value = {
            "ab, valid@mail.com, Pass123, Pass123, Username dưới biên (< 3 ký tự)",
            "user_name_21_chars_xx, valid@mail.com, Pass123, Pass123, Username vượt biên (> 20 ký tự)",
            "bad-user!, valid@mail.com, Pass123, Pass123, Username chứa ký tự đặc biệt",
            "ADMIN, valid@mail.com, Pass123, Pass123, Username trùng tài khoản đã tồn tại (hoa/thường)",
            "newuser1, invalid-email, Pass123, Pass123, Email sai định dạng",
            "newuser2, ADMIN@library.local, Pass123, Pass123, Email trùng tài khoản đã tồn tại (hoa/thường)",
            "newuser3, valid3@mail.com, short, short, Password không thỏa BR-AUTH-02",
            "newuser4, valid4@mail.com, Pass123, Pass999, ConfirmPassword không khớp",
            "newuser5, valid5@mail.com, Pass123, NULL, ConfirmPassword là null"
    })
    @DisplayName("TC_JU_06: Đăng ký thất bại khi vi phạm ràng buộc dữ liệu ném IllegalArgumentException")
    void tcJu06_registerInvalidInputThrowsIllegalArgumentException(
            String username, String email, String password, String confirmPassword, String scenario) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword),
                "Phải ném IllegalArgumentException cho trường hợp: " + scenario
        );
    }
}
