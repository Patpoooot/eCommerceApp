package features.userAuth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Messages shown after the customer generates a discount.
class CustomerTest {
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer("amina", "secret", 0);
    }

    @Test
    void zeroDiscountSaysNoDiscountThisTime() {
        assertEquals("No discount this time.", customer.applyDiscount(0f));
    }

    @Test
    void zeroDiscountSaysNoDiscountEvenWhenOneIsKept() {
        customer.applyDiscount(0.20f);

        assertEquals("No discount this time.", customer.applyDiscount(0f));
    }

    @Test
    void appliedDiscountShowsWholePercent() {
        assertEquals("Discount of 15% applied successfully!", customer.applyDiscount(0.15f));
    }

    @Test
    void weakerDiscountKeepsCurrentOne() {
        customer.applyDiscount(0.50f);

        assertEquals("Discount of 15% is not better than your current discount. Keeping the current one.",
                customer.applyDiscount(0.15f));
    }
}
