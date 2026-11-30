package features.productManagement;

import features.userAuth.Customer;
import features.userRating.Rating;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    private Camera product;

    @BeforeEach
    void setUp() {
        product = new Camera("Canon", "Camera", 0, 10, 100,
                             "Canon", "50mm");
    }

    @Test
    void settersUpdateProductDetails() {
        product.setProductLabel("Nikon");
        product.setProductPrice(200);
        product.setProductQuantity(5);
        product.setProductDiscountPercent(20);

        assertEquals("Nikon", product.getProductLabel());
        assertEquals(200f, product.getProductPrice(), 0.001f);
        assertEquals(5, product.getProductQuantity());
        assertEquals(20f, product.getProductDiscountPercent(), 0.001f);
    }

    @Test
    void productsReceiveDifferentIds() {
        Camera other = new Camera("Nikon", "Camera", 0, 5, 200,
                                  "Nikon", "35mm");

        assertNotEquals(product.getProductID(), other.getProductID());
    }

    @Test
    void averageUsesAllRatings() {
        Customer customer = new Customer("amina", "secret", 0);
        product.getCustomerRatings()
               .addCollectable(new Rating(2, "Okay", customer));
        product.getCustomerRatings()
               .addCollectable(new Rating(4, "Great", customer));

        product.calculateAverageOfStars();

        assertEquals(3f, product.getAverageOfStars(), 0.001f);
    }

    @Test
    void noRatingsKeepsAverageAtZero() {
        // Expected rule: an unrated product stays at zero rather than NaN.
        product.calculateAverageOfStars();

        assertEquals(0f, product.getAverageOfStars(), 0.001f);
    }
}
