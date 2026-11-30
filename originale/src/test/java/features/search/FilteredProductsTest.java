package features.search;

import features.productManagement.*;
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
        camera = new Camera("Canon", "Camera", 0, 10, 100,
                            "Canon", "50mm");
        computer = new Computer("Asus", "Computer", 0, 10, 500,
                                "i5", "GTX", "16GB");
        products.addCollectable(camera);
        products.addCollectable(computer);
    }

    @Test
    void categoryFiltersSelectCorrectProducts() {
        Collection<Product> computers =
                FilteredProducts.filteredProducts(products, 1, 0, 0, 0, 0);
        Collection<Product> cameras =
                FilteredProducts.filteredProducts(products, 2, 0, 0, 0, 0);

        assertEquals(1, computers.getCollection().size());
        assertEquals(computer, computers.getCollection().get(0));
        assertEquals(1, cameras.getCollection().size());
        assertEquals(camera, cameras.getCollection().get(0));
    }

    @ParameterizedTest
    @CsvSource({"100, 500, 2", "100, 100, 1", "101, 499, 0"})
    // Include both price boundaries and a range with no matching products.
    void priceFilterIncludesBoundaries(float min, float max,
                                      int expectedCount) {
        Collection<Product> result =
                FilteredProducts.filteredProducts(products, 3,
                                                   min, max, 0, 0);

        assertEquals(expectedCount, result.getCollection().size());
    }

    @Test
    void ratingFilterSelectsMatchingProduct() {
        Customer customer = new Customer("amina", "secret", 0);
        camera.getCustomerRatings()
              .addCollectable(new Rating(4, "Great", customer));
        camera.calculateAverageOfStars();

        Collection<Product> result =
                FilteredProducts.filteredProducts(products, 4, 0, 0, 3, 4);

        assertEquals(1, result.getCollection().size());
        assertEquals(camera, result.getCollection().get(0));
    }
}
