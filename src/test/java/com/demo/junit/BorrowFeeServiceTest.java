package com.demo.junit;

import com.demo.service.BorrowFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 — Kiểm thử BorrowFeeService (BR-FEE-01..03)")
class BorrowFeeServiceTest {

    private BorrowFeeService borrowFeeService;

    @BeforeEach
    void setUp() {
        borrowFeeService = new BorrowFeeService();
    }

    @ParameterizedTest(name = "{3}: dailyRate={0}, days={1}, memberCode={2}")
    @CsvSource(nullValues = "NULL", value = {
            "0, 5, NULL, dailyRate = 0 (biên không hợp lệ)",
            "-5000, 5, NULL, dailyRate âm",
            "1000000.01, 5, NULL, dailyRate vượt biên 1_000_000",
            "10000, 0, NULL, days = 0 (dưới biên 1)",
            "10000, -3, NULL, days âm",
            "10000, 366, NULL, days = 366 (vượt biên 365)",
            "20000, 5, GOLD50, memberCode không tồn tại"
    })
    @DisplayName("TC_JU_13: Tính phí mượn ném IllegalArgumentException khi dailyRate, days hoặc memberCode không hợp lệ")
    void tcJu13_calculateFeeInvalidInputsThrowException(
            double dailyRate, int days, String memberCode, String scenario) {
        assertThrows(
                IllegalArgumentException.class,
                () -> borrowFeeService.calculateFee(dailyRate, days, memberCode),
                "Phải ném IllegalArgumentException khi: " + scenario
        );
        assertThrows(IllegalArgumentException.class,
                () -> borrowFeeService.calculateFee(Double.NaN, 5, null));
        assertThrows(IllegalArgumentException.class,
                () -> borrowFeeService.calculateFee(Double.POSITIVE_INFINITY, 5, null));
    }

    @ParameterizedTest(name = "days={1} -> expectedFee={2}")
    @CsvSource({
            "10000, 1, 10000",
            "10000, 6, 60000",
            "10000, 7, 66500",
            "10000, 13, 123500",
            "10000, 14, 126000",
            "10000, 29, 261000",
            "10000, 30, 255000",
            "10000, 365, 3102500"
    })
    @DisplayName("TC_JU_14: Kiểm tra mức giảm giá theo thời lượng mượn tại các mốc biên ngày (1, 6, 7, 13, 14, 29, 30, 365)")
    void tcJu14_durationDiscountAtBoundaryDays(double dailyRate, int days, double expectedFee) {
        double actual = borrowFeeService.calculateFee(dailyRate, days, "   ");
        assertEquals(expectedFee, actual, 0.001);
    }

    @Test
    @DisplayName("TC_JU_15: Áp mã STUDENT10 hợp lệ khi afterDuration >= 100_000 và kiểm tra trần giảm tối đa 30_000")
    void tcJu15_student10ValidThresholdAndMaxCap() {
        // Biên đúng bằng 100_000 (20_000 * 5 = 100_000, giảm 10% = 10_000 -> còn 90_000)
        assertEquals(90_000.0, borrowFeeService.calculateFee(20_000, 5, "  student10  "));

        // Chạm trần giảm 30_000 (100_000 * 5 = 500_000, 10% = 50_000 > 30_000 -> chỉ giảm 30_000 còn 470_000)
        assertEquals(470_000.0, borrowFeeService.calculateFee(100_000, 5, "STUDENT10"));
    }

    @Test
    @DisplayName("TC_JU_16: Áp mã VIP20 hợp lệ khi afterDuration >= 200_000 và kiểm tra trần giảm tối đa 80_000")
    void tcJu16_vip20ValidThresholdAndMaxCap() {
        // Biên đúng bằng 200_000 (50_000 * 4 = 200_000, giảm 20% = 40_000 -> còn 160_000)
        assertEquals(160_000.0, borrowFeeService.calculateFee(50_000, 4, "  vip20 "));

        // Chạm trần giảm 80_000 (100_000 * 5 = 500_000, 20% = 100_000 > 80_000 -> chỉ giảm 80_000 còn 420_000)
        assertEquals(420_000.0, borrowFeeService.calculateFee(100_000, 5, "VIP20"));
    }

    @Test
    @DisplayName("TC_JU_17: [BR-FEE-03] Không áp mã STUDENT10 khi subtotal >= 100_000 nhưng afterDuration < 100_000")
    void tcJu17_student10ShouldNotApplyWhenAfterDurationBelow100k() {
        // dailyRate = 10_000, days = 10 -> subtotal = 100_000; giảm 5% thời lượng -> afterDuration = 95_000 (< 100_000)
        // Theo BR-FEE-03: Điều kiện áp dụng STUDENT10 là afterDuration >= 100_000 -> memberDiscount = 0 -> kết quả = 95_000
        double fee = borrowFeeService.calculateFee(10_000, 10, "STUDENT10");
        assertEquals(95_000.0, fee, "afterDuration = 95_000 < 100_000 nên không được áp dụng STUDENT10");
    }

    @Test
    @DisplayName("TC_JU_18: [BR-FEE-03] Không áp mã VIP20 khi subtotal >= 200_000 nhưng afterDuration < 200_000")
    void tcJu18_vip20ShouldNotApplyWhenAfterDurationBelow200k() {
        // dailyRate = 20_000, days = 10 -> subtotal = 200_000; giảm 5% thời lượng -> afterDuration = 190_000 (< 200_000)
        // Theo BR-FEE-03: Điều kiện áp dụng VIP20 là afterDuration >= 200_000 -> memberDiscount = 0 -> kết quả = 190_000
        double fee = borrowFeeService.calculateFee(20_000, 10, "VIP20");
        assertEquals(190_000.0, fee, "afterDuration = 190_000 < 200_000 nên không được áp dụng VIP20");
    }
}
