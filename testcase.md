# Danh sách Test Case — Library Mini (SOF309)

> **Căn cứ thiết kế:** Toàn bộ Test Case được thiết kế bằng Gen AI + RAG bám sát đặc tả nghiệp vụ chuẩn trong `BUSINESS_RULES.md` (áp dụng Phân vùng tương đương — EP, Phân tích giá trị biên — BVA, và Kiểm thử âm — Negative Testing). Kết quả `Actual Result` và `Trạng thái` được ghi nhận trung thực từ lần chạy thực tế trên mã nguồn gốc (không chỉnh sửa `src/main/`).

---

## 1. Bảng tổng hợp kết quả thực thi

| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Pass | Fail (Phát hiện Bug) | Ghi chú |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **JUnit 5** (`com.demo.junit`) | ≥ 12 | **18 TC** *(61 lượt chạy `@ParameterizedTest`)* | 16 | **2** (`TC_JU_17`, `TC_JU_18`) | Unit Test 3 Service + BVA/EP + Mockito. Phát hiện Bug `BR-FEE-03` trong `BorrowFeeService`. |
| **TestNG** (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **10 TC** *(5 `smoke`, 10 `regression`)* | 9 *(Smoke: 5/5)* | **1** (`TC_NG_10`) | Mock 4 Servlet + Extent Report. Group `smoke` Pass 100% (5/5). Phát hiện Bug `BR-BOOK-01` ở `BookServlet.doPost`. |
| **Selenium POM** (`com.demo.selenium`) | ≥ 8 | **9 TC** *(Register: 2, Login: 3, CRUD/Search: 4)* | 8 | **1** (`TC_SE_08`) | Page Object Model + Extent Report + 14 Screenshot. Phát hiện Bug `BR-BOOK-04` lệch tham số `bookId` vs `id`. |
| **Tổng cộng** | **≥ 28** | **37 TC** | **33** | **4 TC (3 Bug hệ thống)** | Đầy đủ Surefire Report, TestNG HTML, Extent Report & Screenshot. |

---

## 2. JUnit 5 Test Cases (`AuthService`, `BookService`, `BorrowFeeService`)

### 2.1. `AuthServiceTest` (`BR-AUTH-01`, `BR-AUTH-02`, `BR-AUTH-03`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_JU_01` | Đăng nhập thành công với tài khoản active (không phân biệt hoa/thường `username`) | `@CsvSource`: `("admin","Admin123")`, `("ADMIN","Admin123")`, `("  student  ","Student123")` | Trả về `User` khác `null`, `active=true`, đúng `role` (`ADMIN` / `USER`) | Trả về đúng đối tượng `User` với `role` tương ứng | **PASS** |
| `TC_JU_02` | Đăng nhập thất bại khi `username`/`password` null, rỗng, user không tồn tại hoặc sai mật khẩu | `@CsvSource`: `(null,"Admin123")`, `("   ","Admin123")`, `("admin",null)`, `("admin","")`, `("unknown_user","Admin123")`, `("admin","admin123")`, `("admin","WrongPass99")` | Trả về `null` cho cả 7 bộ dữ liệu không hợp lệ | Trả về `null` cho cả 7 bộ dữ liệu | **PASS** |
| `TC_JU_03` | Đăng nhập với tài khoản bị khóa (`locked`) | `username="locked"`, `password="Locked123"` (`active=false`) | Ném `IllegalStateException` với message `"Tài khoản đã bị khóa"` | Ném đúng `IllegalStateException("Tài khoản đã bị khóa")` | **PASS** |
| `TC_JU_04` | Kiểm tra chính sách mật khẩu `isValidPassword` tại các giá trị biên (6..32 ký tự) | Biên hợp lệ: `"Abc123"` (6), 32 ký tự; Không hợp lệ: `null`, 5 ký tự, 33 ký tự, `"1234567"`, `"abcdefg"`, `"Abc 123"` | `true` cho biên 6 & 32 ký tự đủ chữ+số; `false` cho tất cả trường hợp vi phạm | Trả về đúng `true`/`false` tại mọi mốc biên | **PASS** |
| `TC_JU_05` | Đăng ký tài khoản mới thành công tại giá trị biên dưới hợp lệ | `username="  u_1  "` (3 ký tự sau trim), `email="  new_user@library.local  "`, `password=confirm="Abc123"` (6 ký tự) | Tạo `User` mới có `id > 0`, `username="u_1"`, `role="USER"`, `active=true` và đăng nhập được | Tạo thành công `User(role="USER", active=true)` và login thành công | **PASS** |
| `TC_JU_06` | Đăng ký thất bại khi vi phạm ràng buộc dữ liệu (biên độ dài, định dạng, trùng lặp, lệch confirm) | `@CsvSource` 9 trường hợp: `username` 2 ký tự / 21 ký tự / ký tự lạ / trùng `"ADMIN"`, `email` sai / trùng `"ADMIN@library.local"`, `password` yếu, `confirmPassword` lệch hoặc `null` | Ném `IllegalArgumentException` cho cả 9 trường hợp | Ném `IllegalArgumentException` cho cả 9 trường hợp | **PASS** |

### 2.2. `BookServiceTest` (`BR-BOOK-02`, `BR-BOOK-03`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_JU_07` | Tạo sách mới thành công tại các giá trị biên dưới & biên trên, tự chuẩn hóa mã in hoa | Biên dưới: `code="  b-1  "`, `title="AI"` (2), `price=0.01`, `copies=0`, `category="IT"` (2). Biên trên: `code` 15 ký tự, `title` 100 ký tự, `price=1_000_000`, `copies=1_000`, `category` 50 ký tự | Tạo thành công cả 2 sách; mã `"  b-1  "` được chuẩn hóa thành `"B-1"` | Tạo thành công cả 2 đầu sách ở biên dưới và biên trên, mã chuẩn hóa `"B-1"` | **PASS** |
| `TC_JU_08` | Tạo sách thất bại khi vi phạm giá trị biên hoặc trùng mã sách đã có | `@CsvSource` 12 trường hợp: `code` null / 2 ký tự / 16 ký tự / chứa `_` / trùng `"bk-001"`, `title` 1 ký tự, `price` = `0`, `-100`, `1_000_000.01`, `copies` = `-1`, `1001`, `category` 1 ký tự | Ném `IllegalArgumentException` cho cả 12 bộ dữ liệu vi phạm | Ném `IllegalArgumentException` cho cả 12 bộ dữ liệu | **PASS** |
| `TC_JU_09` | Cập nhật sách khi `id` tồn tại, `id` không tồn tại hoặc trùng `code` sách khác | Update `id=1` hợp lệ; Update `id=999` (không tồn tại); Update `id=1` nhưng lấy `code="bk-002"` của sách `id=2` | `id=1` cập nhật thành công; `id=999` và trùng mã `"bk-002"` ném `IllegalArgumentException` | Hoạt động đúng ở cả 3 nhánh kiểm tra | **PASS** |
| `TC_JU_10` | Xóa sách với Mockito `DataStore` khi `id` tồn tại và không tồn tại | Mock `DataStore`: `deleteBook(1) -> true`, `deleteBook(999) -> false` | `delete(1)` không ném lỗi; `delete(999)` ném `IllegalArgumentException`; verify gọi đúng 1 lần | Xóa và ném ngoại lệ đúng, `verify(mockStore)` khớp | **PASS** |
| `TC_JU_11` | Tìm kiếm sách khi `keyword` là `null`, rỗng `""` hoặc chỉ chứa khoảng trắng | `@NullAndEmptySource`, `@ValueSource({"   ", "\t"})` | Trả về toàn bộ 5 đầu sách mẫu trong kho | Trả về đúng `5` đầu sách cho cả 4 giá trị đầu vào | **PASS** |
| `TC_JU_12` | Tìm kiếm sách không phân biệt hoa/thường theo `code`, `title`, `category` và từ khóa không khớp | `search("bk-004")`, `search("clean")`, `search("SOFTWARE ENGINEERING")`, `search("non_existent_keyword_xyz")` | Trả về lần lượt `1`, `1`, `2`, và `0` kết quả | Trả về chính xác `1`, `1`, `2`, `0` bản ghi | **PASS** |

### 2.3. `BorrowFeeServiceTest` (`BR-FEE-01`, `BR-FEE-02`, `BR-FEE-03`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_JU_13` | Tính phí mượn ném ngoại lệ khi `dailyRate`, `days` hoặc `memberCode` ngoài biên hợp lệ | `@CsvSource`: `dailyRate` ∈ `{0, -5000, 1000000.01, NaN, Infinity}`, `days` ∈ `{0, -3, 366}`, `memberCode="GOLD50"` | Ném `IllegalArgumentException` cho mọi trường hợp | Ném `IllegalArgumentException` đúng quy định | **PASS** |
| `TC_JU_14` | Kiểm tra giảm giá theo thời lượng mượn tại 8 mốc biên ngày (`1, 6, 7, 13, 14, 29, 30, 365`) | `dailyRate=10_000`, `memberCode="   "`, `days` lần lượt `1, 6` (0%), `7, 13` (5%), `14, 29` (10%), `30, 365` (15%) | Phí tương ứng: `10000`, `60000`, `66500`, `123500`, `126000`, `261000`, `255000`, `3102500` | Trả về chính xác cả 8 mức phí tại biên | **PASS** |
| `TC_JU_15` | Áp mã `STUDENT10` hợp lệ tại biên `afterDuration = 100_000` và kiểm tra trần giảm `30_000` | `(20_000, 5, "  student10  ")` và `(100_000, 5, "STUDENT10")` | Lần lượt trả về `90_000.0` (giảm 10k) và `470_000.0` (chạm trần giảm 30k) | Trả về `90_000.0` và `470_000.0` | **PASS** |
| `TC_JU_16` | Áp mã `VIP20` hợp lệ tại biên `afterDuration = 200_000` và kiểm tra trần giảm `80_000` | `(50_000, 4, "  vip20 ")` và `(100_000, 5, "VIP20")` | Lần lượt trả về `160_000.0` (giảm 40k) và `420_000.0` (chạm trần giảm 80k) | Trả về `160_000.0` và `420_000.0` | **PASS** |
| `TC_JU_17` | **[BR-FEE-03]** Không áp mã `STUDENT10` khi `subtotal >= 100_000` nhưng **`afterDuration < 100_000`** | `dailyRate=10_000`, `days=10`, `memberCode="STUDENT10"` (`subtotal=100_000`, giảm 5% còn `afterDuration=95_000 < 100_000`) | Không đủ điều kiện `afterDuration >= 100_000` -> không giảm thêm, trả về **`95_000.0`** | Trả về **`85_500.0`** *(Bug: code so sánh `subtotal >= 100_000` ở dòng 31 thay vì `afterDuration`)* | **FAIL (Bug #1)** |
| `TC_JU_18` | **[BR-FEE-03]** Không áp mã `VIP20` khi `subtotal >= 200_000` nhưng **`afterDuration < 200_000`** | `dailyRate=20_000`, `days=10`, `memberCode="VIP20"` (`subtotal=200_000`, giảm 5% còn `afterDuration=190_000 < 200_000`) | Không đủ điều kiện `afterDuration >= 200_000` -> không giảm thêm, trả về **`190_000.0`** | Trả về **`152_000.0`** *(Bug: code so sánh `subtotal >= 200_000` ở dòng 35 thay vì `afterDuration`)* | **FAIL (Bug #1)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet`)

| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :---: | :--- | :--- | :--- | :--- | :---: |
| `TC_NG_01` | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | Mock `req.getSession(false) -> null` | Forward về `/WEB-INF/views/login.jsp`, không gọi `sendRedirect` | Forward đúng tới `/WEB-INF/views/login.jsp` | **PASS** |
| `TC_NG_02` | `smoke`, `regression` | `LoginServlet.doPost` đăng nhập hợp lệ | Mock `authService.login("admin","Admin123") -> User(admin)`, `req.getSession(true) -> session` | Lưu `session.setAttribute("currentUser", admin)` và `sendRedirect("/books")` | Lưu `currentUser` vào session và redirect `/books` | **PASS** |
| `TC_NG_03` | `regression` | `LoginServlet.doPost` tài khoản bị khóa | Mock `authService.login("locked","Locked123")` ném `IllegalStateException("Tài khoản đã bị khóa")` | Gán `req.setAttribute("error", "Tài khoản đã bị khóa")` và forward `login.jsp` | Gán đúng `error` attribute và forward `login.jsp` | **PASS** |
| `TC_NG_04` | `smoke`, `regression` | `RegisterServlet.doPost` đăng ký thành công | Mock `authService.register(...) -> User(student02)` | Gán attribute `success` và forward sang `/WEB-INF/views/login.jsp` | Gán `success` và forward sang `login.jsp` | **PASS** |
| `TC_NG_05` | `regression` | `RegisterServlet.doPost` dữ liệu không hợp lệ | Mock `authService.register(...)` ném `IllegalArgumentException("Tên đăng nhập đã tồn tại")` | Gán `error`, giữ lại attribute `username` & `email`, forward `register.jsp` | Giữ đúng `username`, `email`, gán `error` và forward `register.jsp` | **PASS** |
| `TC_NG_06` | `smoke`, `regression` | `LogoutServlet.doPost` / `doGet` đăng xuất | Mock `req.getSession(false) -> session` | Gọi `session.invalidate()` và `resp.sendRedirect("/login")` | Đã hủy session và redirect về `/login` | **PASS** |
| `TC_NG_07` | `smoke`, `regression` | `BookServlet.doGet` khi chưa đăng nhập | Mock `req.getSession(false) -> null` | `resp.sendRedirect("/login")` và không tương tác với `bookService` | Redirect về `/login`, `verifyNoInteractions(bookService)` đạt | **PASS** |
| `TC_NG_08` | `regression` | `BookServlet.doGet` đã đăng nhập kèm `keyword` tìm kiếm | Mock `session.getAttribute("currentUser") -> User`, `keyword="Clean"` | Gọi `bookService.search("Clean")`, gán `books` + `keyword`, forward `books.jsp` | Gọi đúng `search("Clean")` và forward `books.jsp` | **PASS** |
| `TC_NG_09` | `regression` | `BookServlet.doPost` đã đăng nhập thêm mới sách hợp lệ | Mock `currentUser` trong session, `action="save"`, `id=""`, `code="BK-009"`, `price="25000"`, `copies="5"` | Gọi `bookService.create(...)`, gán `success="Thêm sách mới thành công"`, forward `books.jsp` | Tạo sách thành công và forward `books.jsp` | **PASS** |
| `TC_NG_10` | `regression` | **[BR-BOOK-01]** `BookServlet.doPost` khi **chưa đăng nhập** gửi yêu cầu xóa sách | Mock `req.getSession(false) -> null`, `action="delete"`, `id="1"` | Phải `resp.sendRedirect("/login")` và **không được gọi `bookService.delete(1)`** | **Không redirect `/login`**, `BookServlet.doPost` thiếu kiểm tra `isAuthenticated(req)` nên vẫn gọi `bookService.delete(1)` | **FAIL (Bug #2)** |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `books.jsp`)

| ID | Tên Test Case | Các bước thực hiện (POM) | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_SE_01` | Đăng ký tài khoản mới thành công với dữ liệu động & đăng nhập ngay | Mở `/register` -> nhập `u_<ts>_<seq>`, email động, `Pass1234` -> bấm `#btn-register` -> đăng nhập với user vừa tạo | Hiển thị `#success-msg` ở `/login`; đăng nhập chuyển tới `/books` hiện `#welcome-user` chứa username mới | Đăng ký & đăng nhập thành công, đã lưu screenshot `TC_SE_01_registered` | **PASS** |
| `TC_SE_02` | Đăng ký thất bại khi mật khẩu xác nhận không khớp | Mở `/register` -> nhập `u_<ts>_<seq>`, email động, `Pass1234` và `Mismatch999` -> bấm `#btn-register` | Ở lại `/register`, hiển thị `#error-msg` báo không khớp, giữ nguyên `username` và `email` trên ô nhập | Hiển thị đúng `#error-msg`, giữ nguyên `username` và `email` | **PASS** |
| `TC_SE_03` | Đăng nhập thành công với `admin` và đăng xuất | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` -> kiểm tra `#welcome-user` -> bấm `#btn-logout` | Vào `/books` hiện `"Xin chào, admin"`; bấm `#btn-logout` quay về `/login` | Chuyển hướng `/books` và đăng xuất về `/login` đúng đặc tả | **PASS** |
| `TC_SE_04` | Đăng nhập thất bại với tài khoản bị khóa (`locked`) | Mở `/login` -> nhập `locked` / `Locked123` -> bấm `#btn-login` | Ở lại `/login`, hiển thị `#error-msg` `"Tài khoản đã bị khóa"` | Hiển thị đúng `#error-msg` `"Tài khoản đã bị khóa"` | **PASS** |
| `TC_SE_05` | Chặn truy cập trái phép `GET /books` khi chưa đăng nhập | Mở trình duyệt mới (chưa login), điều hướng trực tiếp tới `/books` | Tự động redirect về trang `/login` (`#login-form` hiển thị) | Redirect về `/login` thành công | **PASS** |
| `TC_SE_06` | Thêm sách mới thành công với mã sách động `BK-<6 số>` | Đăng nhập `admin` -> điền `#book-form` với mã động `BK-<6 số>` -> bấm `#btn-save` | Hiển thị `#success-msg` `"Thêm sách mới thành công"` và xuất hiện dòng `tr[data-book-code]` trong `#book-table` | Thêm thành công, hiển thị dòng sách mới trong bảng (kèm screenshot) | **PASS** |
| `TC_SE_07` | Tìm kiếm sách theo mã sách và làm mới kết quả tìm kiếm | Tạo sách mã động `BK-<6 số>` -> nhập mã vào `#search-input`, bấm `#btn-search` -> sau đó tìm rỗng `""` | Khi lọc theo mã duy nhất hiển thị đúng `1` dòng; khi tìm rỗng trả về toàn bộ danh sách (`>= 5` sách) | Lọc chính xác `1` dòng và khôi phục đầy đủ danh sách khi tìm rỗng | **PASS** |
| `TC_SE_08` | **[BR-BOOK-04]** Cập nhật thông tin sách trên giao diện qua nút `#btn-edit-{id}` | Tạo sách mã `BK-<6 số>` -> bấm `#btn-edit-{id}` nạp lên form (`#book-id` có ID) -> sửa `title`, `price`, `copies` -> bấm `#btn-save` | Cập nhật đúng bản ghi có `id` đó và hiển thị `#success-msg` `"Cập nhật sách thành công"` | Hiển thị `#error-msg` **`"Mã sách đã tồn tại: BK-..."`** *(Bug: `books.jsp` đặt `name="bookId"` nhưng `BookServlet` đọc `req.getParameter("id")` nên gọi nhầm `create` thay vì `update` — đã chụp screenshot lỗi)* | **FAIL (Bug #3)** |
| `TC_SE_09` | Xóa sách trên giao diện qua nút `#btn-delete-{id}` | Tạo sách mã động `BK-<6 số>` -> bấm `#btn-delete-{id}` ở dòng tương ứng | Hiển thị `#success-msg` `"Đã xóa sách thành công"` và dòng sách biến mất khỏi `#book-table` | Xóa thành công, hiển thị `#success-msg` và dòng sách không còn trong bảng | **PASS** |
