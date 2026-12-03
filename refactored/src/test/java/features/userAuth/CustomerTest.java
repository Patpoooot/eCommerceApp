package features.userAuth;

import features.productManagement.Camera;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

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

    @ParameterizedTest
    @ValueSource(ints = {1, 4})
    void ratingFromOneToFourIsAddedToTheProduct(int stars) {
        Camera camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");

        customer.rate(camera, stars, "feedback");

        assertEquals(1, camera.getCustomerRatings().getCollection().size());
        assertEquals(stars, camera.getAverageOfStars(), 0.001f);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 5})
    void ratingOutsideOneToFourIsRejected(int stars) {
        Camera camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");

        assertThrows(IllegalArgumentException.class, () -> customer.rate(camera, stars, "feedback"));

        assertTrue(camera.getCustomerRatings().getCollection().isEmpty());
    }
}
