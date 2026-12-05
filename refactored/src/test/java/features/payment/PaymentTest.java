package features.payment;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

class PaymentTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "\n12/30\n123\n",
            "1234\n\n123\n",
            "1234\n12/30\n\n",
            "  \n12/30\n123\n",
            "1234\n\t\n123\n",
            "1234\n12/30\n  \n"
    })
    void missingCardDetailsAreRejectedBeforeCreditCheck(String answers) {
        try (Scanner input = new Scanner(answers)) {
            Payment payment = new Payment(input,
                    amount -> fail("Incomplete card details must stop payment before the credit check"));

            assertFalse(payment.pay(180f));
        }
    }
}
