package features.search;

import features.productManagement.Camera;
import features.productManagement.Computer;
import features.productManagement.Product;
import features.userAuth.Customer;
import features.userRating.Rating;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class FilteredProductsTest {
    private Collection<Product> products;
    private Camera camera;
    private Computer computer;

    @BeforeEach
    void setUp() {
        products = new Collection<>();
        camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        computer = new Computer("Asus", "Computer", 0, 10, 500, "i5", "GTX", "16GB");
        products.addCollectable(camera);
        products.addCollectable(computer);
    }

    @Test
    void categoryFilterUsesCodesForBothExistingCategories() {
        Collection<Product> computers = FilteredProducts.byCategory(products, "PC");
        Collection<Product> cameras = FilteredProducts.byCategory(products, "CAM");

        assertEquals(1, computers.getCollection().size());
        assertTrue(computer == computers.getCollection().get(0));
        assertEquals(1, cameras.getCollection().size());
        assertTrue(camera == cameras.getCollection().get(0));
        assertTrue(FilteredProducts.byCategory(products, "UNKNOWN").getCollection().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"100, 500, 2", "100, 100, 1", "101, 499, 0"})
    void priceRangePreservesInclusiveBoundaries(float min, float max, int count) {
        assertEquals(count, FilteredProducts.byPriceRange(products, min, max).getCollection().size());
    }

    @Test
    void ratingRangePreservesInclusiveBoundaries() {
        Customer customer = new Customer("amina", "secret", 0);
        camera.getCustomerRatings().addCollectable(new Rating(4, "Great", customer));
        camera.calculateAverageOfStars();

        Collection<Product> result = FilteredProducts.byRatingRange(products, 4, 4);

        assertEquals(1, result.getCollection().size());
        assertTrue(camera == result.getCollection().get(0));
    }
}
