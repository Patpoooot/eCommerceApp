package features.search;

import features.productManagement.Camera;
import features.productManagement.Product;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SearchProductTest {
    private Collection<Product> products;
    private Camera camera;

    @BeforeEach
    void setUp() {
        products = new Collection<>();
        camera = new Camera("Canon", "Camera", 0, 10, 100,
                            "Canon", "50mm");
        products.addCollectable(camera);
    }

    @ParameterizedTest
    // The same product should be found regardless of letter case.
    @ValueSource(strings = {"Canon", "CANON", "canon"})
    void searchIgnoresLetterCase(String label) {
        assertEquals(camera, SearchProduct.search(label, products));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Nikon", "", "Unknown"})
    void missingLabelReturnsNull(String label) {
        assertNull(SearchProduct.search(label, products));
    }

    @Test
    void emptyCatalogueReturnsNull() {
        assertNull(SearchProduct.search("Canon", new Collection<>()));
    }
}
