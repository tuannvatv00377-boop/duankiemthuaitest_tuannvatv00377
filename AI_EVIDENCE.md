# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 Giai đoạn Ứng dụng AI (Y6)

---

## Phần 1: Test Plan Ngắn gọn (Y2)

### 1.1. Mục tiêu kiểm thử (Objectives)
- Xác minh toàn diện tính đúng đắn của ứng dụng **Library Mini** ở cả 3 tầng kiến trúc (**Service → Servlet → Web UI JSP**) đối chiếu nghiêm ngặt với nguồn chân lý duy nhất `BUSINESS_RULES.md`.
- Tự động hóa tối thiểu 28 Test Cases (thực tế triển khai **37 Test Cases** / **80 lượt thực thi**) và tích hợp vào pipeline CI/CD GitHub Actions kèm xuất báo cáo tự động.
- Phát hiện và ghi nhận trung thực các lỗi nghiệp vụ/bảo mật/giao diện tồn tại trong `src/main/` mà **không tự ý chỉnh sửa mã nguồn DEV**.

### 1.2. Phạm vi kiểm thử (Scope)
- **Trong phạm vi (In-Scope):**
  - **Unit Test (JUnit 5):** `AuthService` (`login`, `isValidPassword`, `register`), `BookService` (`create`, `update`, `delete`, `search`, `findAll`), `BorrowFeeService` (`calculateFee`).
  - **Servlet / Integration Test (TestNG + Mockito):** `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet` (kiểm soát session, điều hướng `forward`/`sendRedirect`, phân nhóm `smoke` và `regression`).
  - **E2E UI Test (Selenium WebDriver POM):** Giao diện `/register`, `/login`, `/logout`, và `/books` (Thêm, Tìm kiếm, Cập nhật, Xóa).
- **Ngoài phạm vi (Out-of-Scope):** Kiểm thử hiệu năng tải cao (Load/Stress Test), kiểm thử khả năng tương thích đa trình duyệt ngoài Chromium/Chrome.

### 1.3. Công cụ & Môi trường (Tools & Environment)
| Thành phần | Cấu hình / Công cụ sử dụng |
| :--- | :--- |
| Ngôn ngữ & Build | Java 17+ (chạy tốt trên JDK 17 & 21), Apache Maven 3.9+, Maven Surefire Plugin `3.5.2` |
| Web Container | Embedded Apache Tomcat `10.1.34` (`AppServer.java`, cổng mặc định `8080`) |
| Unit & Servlet Test | JUnit Jupiter `5.11.4` (`@ParameterizedTest`), TestNG `7.10.2`, Mockito `5.14.2` |
| UI Automation | Selenium WebDriver `4.27.0` (Page Object Model, Chrome & `--headless=new` trên CI) |
| Báo cáo & CI/CD | Surefire XML/TXT, TestNG `emailable-report.html`, ExtentReports `5.1.2` + Screenshot PNG, GitHub Actions |

### 1.4. Chiến lược dữ liệu kiểm thử (Test Data Strategy)
- **Tầng JUnit 5:** Gọi `DataStore.getInstance().reset()` trong `@BeforeEach` trước mỗi test để luôn nạp lại dữ liệu gốc sạch từ `users.csv` (3 tài khoản mẫu) và `books.csv` (5 đầu sách mẫu, gồm `BK-004` có `copies = 0`).
- **Tầng TestNG:** Cô lập hoàn toàn tầng Servlet khỏi `DataStore` bằng cách tiêm mock `AuthService` / `BookService` qua constructor và mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`.
- **Tầng Selenium POM:** Sinh dữ liệu động độc lập theo thời gian thực + bộ đếm nguyên tử (`u_<timestamp>_<seq>` khớp `^[a-zA-Z0-9_]{3,20}$` và `BK-<6 chữ số>` khớp `^[A-Z0-9-]{3,15}$`), không xóa 5 sách gốc nhằm đảm bảo chạy lặp lại bộ test Selenium nhiều lần liên tiếp trên cùng tiến trình RAM của `AppServer` không bao giờ bị trùng dữ liệu.

### 1.5. Tiêu chí Pass / Fail & Hoàn thành (Entry / Exit Criteria)
- **Tiêu chí Pass của từng Test Case:** Hành vi thực tế của hệ thống khớp 100% với đặc tả trong `BUSINESS_RULES.md`. Nếu mã nguồn `src/main/` xử lý sai đặc tả, test phải **FAIL** đúng kỳ vọng để phơi bày Bug.
- **Tiêu chí hoàn thành dự án:**
  - Hoàn thành ≥ 28 TC (đạt **37 TC**: 18 JUnit + 10 TestNG + 9 Selenium).
  - Bộ `smoke` (`mvn test -Ptestng -Dgroups=smoke`) đạt **100% PASS (5/5)**.
  - Xuất đầy đủ Surefire Report, TestNG HTML Report, Extent Report và ảnh chụp màn hình UI (`target/screenshots/`).
  - Workflow GitHub Actions chạy xanh và upload đầy đủ toàn bộ Artifacts báo cáo kiểm thử.

---

## Phần 2: Minh chứng 5 Giai đoạn Ứng dụng AI (Y6)

### Giai đoạn 1: Gen AI + RAG phân tích `BUSINESS_RULES.md` & Thiết kế Test Case
- **Prompt đã dùng:**
  > *"Đóng vai QA Lead. Hãy đọc ngữ cảnh tài liệu đặc tả `BUSINESS_RULES.md` đính kèm (từ `BR-AUTH-01` đến `BR-FEE-03` và mục 5 bảng ID HTML). Áp dụng kỹ thuật Phân vùng tương đương (EP), Phân tích giá trị biên (BVA) và Negative Testing để thiết kế danh sách Test Case cho 3 tầng: JUnit 5 (`AuthService`, `BookService`, `BorrowFeeService` ≥ 12 TC), TestNG (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet` ≥ 8 TC, có tag `smoke` ≥ 3 TC) và Selenium POM (`/register`, `/login`, `/books` ≥ 8 TC). Đặc biệt lưu ý các điều kiện biên dễ có lỗi logic như `afterDuration` vs `subtotal` ở `BR-FEE-03` và kiểm tra phiên đăng nhập ở `BR-BOOK-01`."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** AI trích xuất chính xác các mốc biên số học từ `BUSINESS_RULES.md` (`password` 5/6/32/33 ký tự; `code` 2/3/15/16 ký tự; `price` 0 / 0.01 / 1,000,000 / 1,000,000.01; `copies` -1 / 0 / 1000 / 1001; `days` 0 / 1 / 6 / 7 / 13 / 14 / 29 / 30 / 365 / 366; ngưỡng ưu đãi 100,000 và 200,000 cùng mức trần 30,000 và 80,000).
  - **Hiệu chỉnh của sinh viên:**
    1. Bổ sung 2 Test Case biên chuyên biệt `TC_JU_17` (`dailyRate=10_000, days=10, STUDENT10` → `subtotal=100_000` nhưng `afterDuration=95_000 < 100_000`) và `TC_JU_18` (`dailyRate=20_000, days=10, VIP20` → `subtotal=200_000` nhưng `afterDuration=190_000 < 200_000`) để bóc tách sự khác biệt giữa `subtotal` và `afterDuration`.
    2. Tách rõ Test Case `TC_NG_10` kiểm thử bảo mật `POST /books` khi `session == null` vào nhóm `regression` (giữ nhóm `smoke` gồm 5 luồng cốt lõi sạch để phục vụ cổng kiểm tra nhanh trên CI).

---

### Giai đoạn 2: Sinh code Unit Test (JUnit 5), Servlet Test (TestNG + Mockito) & Page Object (Selenium POM)
- **Prompt đã dùng:**
  > *"Từ danh sách 37 Test Case đã chốt và bảng tra cứu HTML ID ở mục 5 `BUSINESS_RULES.md`, hãy sinh: (1) 3 class JUnit 5 sử dụng `@ParameterizedTest`, `@CsvSource`, `@BeforeEach` gọi `DataStore.getInstance().reset()` và Mockito; (2) 4 class `*ServletTestNG` phân nhóm `groups = {"smoke", "regression"}` kèm `ITestListener` xuất ExtentReports; (3) 3 Page Object (`LoginPage`, `RegisterPage`, `BooksPage`) và 3 class Selenium Test dùng dữ liệu động `BK-<6 số>` để chạy lặp lại không trùng trên RAM."*
- **Kết quả AI & Hiệu chỉnh của sinh viên:**
  - **Điểm AI làm tốt:** Sinh code sạch, tận dụng constructor injection có sẵn của các Service và Servlet (`new LoginServlet(mockAuthService)`, `new BookServlet(mockBookService)`), gom gọn hàng chục ca kiểm thử biên bằng `@ParameterizedTest`.
  - **Hiệu chỉnh của sinh viên:**
    1. **Tránh xung đột tên file với Maven Surefire:** Ban đầu AI đặt tên listener là `ExtentTestNGListener.java` và lớp cha Selenium là `BaseSeleniumTest.java`. Khi đối chiếu `pom.xml`, profile `testng-groups` và `selenium` quét `<include>**/*Test*.java</include>`, sẽ khiến Surefire nhận nhầm class hỗ trợ là test class. Sinh viên đổi tên thành `ServletExtentReportListener.java` và `abstract class BaseSeleniumSupport` để Surefire chỉ chạy đúng các class kiểm thử thực sự.
    2. **Gắn `@Listeners(ServletExtentReportListener.class)` trực tiếp lên class TestNG:** Trong `pom.xml`, khi chạy `-Dgroups=smoke`, profile `testng-groups` dùng `<suiteXmlFiles combine.self="override"/>` (bỏ qua `testng.xml`). Nhờ gắn thêm `@Listeners` ở mức class, Extent Report vẫn luôn được sinh ra ngay cả khi chạy riêng group `smoke`.
    3. **Chống trùng mã sách khi chạy nhanh trong cùng mili-giây:** Kết hợp `(System.currentTimeMillis() / 10) % 100_000` với `AtomicInteger` để sinh mã `BK-xxxxxN` vừa đúng chuẩn 9 ký tự `^[A-Z0-9-]{3,15}$`, vừa tuyệt đối không đụng độ giữa các test chạy liên tiếp.

---

### Giai đoạn 3: Debug Stack Trace / Lỗi vòng đời chụp Screenshot trong Selenium + JUnit 5
- **Tình huống lỗi & Prompt Debug đã dùng:**
  > *"Khi tích hợp chụp màn hình tự động bằng `TestWatcher.testFailed()` trong JUnit 5 kết hợp đóng trình duyệt ở `@AfterEach`, Selenium ném lỗi `org.openqa.selenium.NoSuchSessionException: Session ID is null. Using WebDriver after calling quit()?` khiến không chụp được ảnh màn hình lúc test `TC_SE_08` bị Fail. Hãy giải thích thứ tự lifecycle của JUnit 5 Extension và sửa lỗi này."*
- **Kết quả AI phân tích & Cách khắc phục:**
  - **Nguyên nhân gốc rễ:** Trong vòng đời JUnit Jupiter, `@AfterEach` (nơi gọi `driver.quit()`) được thực thi **trước** `TestWatcher.testFailed()`. Do đó khi vào tới `TestWatcher`, phiên ChromeDriver đã bị đóng.
  - **Giải pháp áp dụng trong `BaseSeleniumSupport.java`:** Thay `TestWatcher` bằng `@RegisterExtension AfterTestExecutionCallback`. Hook này chạy **ngay sau khi hàm `@Test` vừa kết thúc hoặc ném AssertionError và chạy trước `@AfterEach`**, giúp chụp trọn vẹn màn hình lỗi (ví dụ thông báo đỏ `#error-msg` `"Mã sách đã tồn tại..."` ở `TC_SE_08`), đính kèm đường dẫn tương đối `../screenshots/...` vào ExtentReport rồi mới gọi `driver.quit()`.

---

### Giai đoạn 4: Sinh & Giải thích file YAML GitHub Actions (`.github/workflows/ci.yml`)
- **Prompt đã dùng:**
  > *"Hãy viết workflow GitHub Actions `.github/workflows/ci.yml` cho dự án Maven Java 17 này thỏa các yêu cầu: tự chạy khi `push`/`pull_request`, có bước chạy riêng group `smoke` (`mvn test -Ptestng -Dgroups=smoke`), khởi chạy nền `AppServer` chờ port 8080 sẵn sàng rồi chạy Selenium với Chrome `--headless=new`, và upload toàn bộ Surefire Report, Extent Report, Screenshot lên GitHub Actions Artifacts ngay cả khi có test case Fail do phát hiện bug của hệ thống."*
- **Giải thích chi tiết cấu trúc `.github/workflows/ci.yml`:**
  1. **Triggers (`on: push`, `pull_request`, `workflow_dispatch`):** Tự động kích hoạt khi đẩy code, tạo PR hoặc bấm chạy thủ công trên tab Actions.
  2. **Environment Setup:** Sử dụng `actions/setup-java@v4` (Temurin JDK 17 + cache `~/.m2`) và `browser-actions/setup-chrome@v1` để cài đặt Google Chrome tương thích trên `ubuntu-latest`.
  3. **Strict Smoke Gate (`mvn test -Ptestng -Dgroups=smoke`):** Chạy đầu tiên không bật cờ bỏ qua lỗi — đảm bảo 5 luồng `smoke` cốt lõi bắt buộc phải Pass 100%.
  4. **lưu tách biệt báo cáo từng giai đoạn (`target/ci-reports/1-testng-smoke`, `2-junit5`, `3-testng-full`, `4-selenium`):** Vì mỗi lần gọi `mvn test` Surefire sẽ ghi đè `target/surefire-reports/`, workflow sao lưu báo cáo của từng profile ra thư mục riêng trước khi chạy bộ tiếp theo, đồng thời dùng `-Dmaven.test.failure.ignore=true` ở các bộ full regression để ghi nhận trọn vẹn 3 bug trong báo cáo mà không làm đứt gãy các bước phía sau.
  5. **Khởi động nền `AppServer` & Health-check:** Dùng `nohup mvn exec:java > target/appserver.log 2>&1 &` lưu `APP_PID` vào `$GITHUB_ENV`, kết hợp vòng lặp `curl` kiểm tra HTTP `200` tại `http://localhost:8080/login` tối đa 30 giây trước khi kích hoạt `mvn test -Pselenium -Dheadless=true` (tự bật `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage`).
  6. **Dọn dẹp & Upload Artifacts (`if: always()`):** Dừng tiến trình `AppServer` và dùng `actions/upload-artifact@v4` tải toàn bộ `target/ci-reports/`, `target/surefire-reports/`, `target/extent-reports/` và `target/screenshots/` lên GitHub Actions Artifacts.

---

### Giai đoạn 5: AI Code Review, Quyết định tiếp thu & Đối soát 3 Bug thực tế phát hiện được

#### 5.1. AI Code Review & Quyết định của sinh viên
- **Đề xuất từ AI được tiếp thu:**
  1. Sử dụng `WebDriverWait` (`ExpectedConditions.visibilityOfElementLocated` / `elementToBeClickable`) trong cả 3 Page Object thay cho `Thread.sleep()`, giúp bộ 9 test Selenium chạy ổn định và hoàn tất chỉ trong ~30 giây.
  2. Sử dụng đường dẫn ảnh tương đối `../screenshots/<file>.png` trong `ExtentReports` thay vì đường dẫn tuyệt đối `C:\Users\...`, giúp khi giảng viên tải file ZIP hoặc tải Artifact từ GitHub Actions về máy khác mở file HTML vẫn hiển thị đầy đủ hình ảnh.
- **Đề xuất từ AI bị sinh viên từ chối (Bác bỏ có chọn lọc):**
  - *Đề xuất của AI:* Sửa `BookServlet.java` và `BorrowFeeService.java` để toàn bộ 37/37 test đều báo xanh 100%.
  - *Quyết định của sinh viên:* **Từ chối**, tuân thủ tuyệt đối nguyên tắc đề bài (*"tuyệt đối không tự ý sửa code phần DEV trong `src/main/`"* và *"Nếu phát hiện hành vi của `src/main/` sai khác với `BUSINESS_RULES.md`, đó là lỗi của hệ thống (Bug)"*). Giữ nguyên assertion chuẩn theo `BUSINESS_RULES.md` để bộ test phản ánh trung thực 3 lỗi thực tế.

#### 5.2. Danh sách 3 Bug thực tế phát hiện được (Fail đúng theo `BUSINESS_RULES.md`)

1. **Bug #1 — Sai điều kiện áp dụng mã giảm giá thành viên tại tầng Service (`BR-FEE-03`)**
   - **Test Case phát hiện:** `TC_JU_17` và `TC_JU_18` (`BorrowFeeServiceTest` — JUnit 5).
   - **Vị trí lỗi:** `src/main/java/com/demo/service/BorrowFeeService.java` (dòng `31` và `35`).
   - **Đặc tả `BUSINESS_RULES.md` (`BR-FEE-03`):** Điều kiện áp dụng mã `STUDENT10` là **`afterDuration >= 100_000`**; mã `VIP20` là **`afterDuration >= 200_000`** (tức phải so sánh trên số tiền **sau khi đã trừ chiết khấu thời lượng mượn**).
   - **Thực tế trong code:** Code lại kiểm tra `if (subtotal >= MIN_ORDER_STUDENT)` và `if (subtotal >= MIN_ORDER_VIP)`. Khi mượn 10 ngày với giá `10,000`/ngày (`subtotal = 100,000`, giảm 5% thời lượng còn `afterDuration = 95,000 < 100,000`), hệ thống vẫn giảm nhầm thêm 10% `STUDENT10` trả về `85,500` thay vì `95,000` (tương tự `VIP20` trả về `152,000` thay vì `190,000`).

2. **Bug #2 — Lỗ hổng bảo mật thiếu kiểm tra đăng nhập ở `POST /books` tại tầng Servlet (`BR-BOOK-01`)**
   - **Test Case phát hiện:** `TC_NG_10` (`BookServletTestNG` — TestNG).
   - **Vị trí lỗi:** `src/main/java/com/demo/servlet/BookServlet.java` (phương thức `doPost`, dòng `46`).
   - **Đặc tả `BUSINESS_RULES.md` (`BR-BOOK-01`):** Mọi request **`GET /books` và `POST /books`** khi chưa đăng nhập (`session == null` hoặc `currentUser == null`) đều phải redirect về `/login` và tuyệt đối không được thêm/sửa/xóa dữ liệu.
   - **Thực tế trong code:** `doGet()` có gọi `if (!isAuthenticated(req))` để redirect về `/login`, nhưng `doPost()` **bỏ sót hoàn toàn bước kiểm tra `isAuthenticated(req)`**, cho phép người dùng chưa đăng nhập gửi POST request trực tiếp để thêm/sửa/xóa sách trái phép.

3. **Bug #3 — Lỗi không thể Cập nhật (Update) sách trên giao diện do lệch tên tham số form (`BR-BOOK-04`)**
   - **Test Case phát hiện:** `TC_SE_08` (`BooksCrudSeleniumTest` — Selenium POM, kèm ảnh chụp màn hình lỗi trong `target/screenshots/`).
   - **Vị trí lỗi:** `src/main/webapp/WEB-INF/views/books.jsp` (dòng `52`) và `src/main/java/com/demo/servlet/BookServlet.java` (dòng `57`).
   - **Đặc tả `BUSINESS_RULES.md` (`BR-BOOK-04`):** Bấm `#btn-edit-{id}` nạp dữ liệu (gồm `#book-id`) lên `#book-form` → chỉnh sửa → bấm `#btn-save` → phải cập nhật đúng bản ghi có `id` đó và hiển thị `#success-msg`.
   - **Thực tế trong code:** Trong `books.jsp` dòng 52 khai báo `<input type="hidden" id="book-id" name="bookId" value=""/>` (`name="bookId"`), trong khi `BookServlet.doPost` dòng 57 lại đọc `String idParam = req.getParameter("id")`. Vì `idParam` luôn nhận `null`, mọi thao tác Sửa sách trên UI đều bị hiểu nhầm thành Tạo sách mới (`bookService.create`), dẫn tới lỗi `#error-msg`: *"Mã sách đã tồn tại: BK-..."* (nếu giữ nguyên mã sách) hoặc tạo thêm bản ghi mới (nếu đổi mã sách).
