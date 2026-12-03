package features.promotions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class DiscountStrategyTest {

    @Test
    void noDiscountChargesFullAmount() {
        DiscountStrategy strategy = new NoDiscount();

        assertEquals(180f, strategy.apply(180f), 0.001f);
    }

    @ParameterizedTest(name = "rate {0} on 100 = {1}")
    @CsvSource({"0, 100", "0.15, 85", "0.20, 80", "0.50, 50", "1, 0"})
    void percentageDiscountReducesAmount(float rate, float expected) {
        DiscountStrategy strategy = new PercentageDiscount(rate);

        assertEquals(expected, strategy.apply(100f), 0.001f);
    }

    @ParameterizedTest
    @ValueSource(floats = {-0.1f, 1.1f})
    void rateOutsideZeroToOneIsRejected(float rate) {
        assertThrows(IllegalArgumentException.class, () -> new PercentageDiscount(rate));
    }
}
