package features.search;

import java.util.List;

import features.productManagement.Camera;
import features.productManagement.Computer;
import features.productManagement.Product;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SearchProductTest {
    private Computer asus124;
    private Computer asus125;
    private Collection<Product> products;

    @BeforeEach
    void setUp() {
        asus124 = new Computer("asus-124", "Laptop", 0, 5, 1500, "i5", "gtx1050", "16gb");
        asus125 = new Computer("asus-125", "Laptop", 0, 5, 1800, "i5", "gtx", "16gb");
        products = new Collection<>();
        products.addCollectable(asus124);
        products.addCollectable(asus125);
        products.addCollectable(new Camera("canon-911", "Camera", 0, 5, 4700, "Canon", "x9mm"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"asus", "ASUS", "sus-12"})
    void partOfTheLabelFindsEveryMatch(String input) {
        assertEquals(List.of(asus124, asus125), SearchProduct.search(input, products).getCollection());
    }

    @Test
    void fullLabelFindsThatProduct() {
        assertEquals(List.of(asus124), SearchProduct.search("asus-124", products).getCollection());
    }

    @Test
    void noMatchGivesAnEmptyResult() {
        assertTrue(SearchProduct.search("nikon", products).getCollection().isEmpty());
    }
}
