package features.utilityClasses;

import features.productManagement.Camera;
import features.productManagement.Product;
import features.userAuth.Customer;
import features.userAuth.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CollectionTest {
    private Collection<Product> products;
    private Camera camera;

    @BeforeEach
    void setUp() {
        products = new Collection<>();
        camera = new Camera("Canon", "Camera", 0, 10, 100,
                            "Canon", "50mm");
    }

    @Test
    void addedProductCanBeFoundById() {
        products.addCollectable(camera);

        assertEquals(1, products.getCollection().size());
        assertEquals(0, products.findProductById(camera.getProductID()));
    }

    @Test
    void removedProductCannotBeFound() {
        products.addCollectable(camera);

        products.removeCollectable(camera);

        assertTrue(products.getCollection().isEmpty());
        assertEquals(-1, products.findProductById(camera.getProductID()));
    }

    @Test
    void missingProductReturnsMinusOne() {
        assertEquals(-1, products.findProductById(-1));
    }

    @Test
    void userSearchReturnsPositionRatherThanId() {
        // IDs are global counters; search returns the position in this collection.
        Collection<User> users = new Collection<>();
        Customer customer = new Customer("amina", "secret", 0);
        users.addCollectable(customer);

        assertEquals(0, users.findUserById(customer.getUserID()));
        assertEquals(-1, users.findUserById(-1));
    }
}