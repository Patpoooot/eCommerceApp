package features.payment;

import features.shoppingCart.Cart;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import support.TestInput;

import static org.junit.jupiter.api.Assertions.*;

class PaymentTest {

    // One valid case, then each required field missing in turn.
    @ParameterizedTest
    @CsvSource({
        "1234567812345678, 12/30, 123, true",
        "'', 12/30, 123, false",
        "1234567812345678, '', 123, false",
        "1234567812345678, 12/30, '', false"
    })
    void paymentRejectsMissingInformation(String card, String expiry,
                                         String cvv, boolean expected)
            throws Exception {
        String input = card + "\n" + expiry + "\n" + cvv + "\n";

        try (TestInput ignored = new TestInput(Payment.class, input)) {
            boolean result = Payment.processPayment(new Cart());

            assertEquals(expected, result);
        }
    }
}
