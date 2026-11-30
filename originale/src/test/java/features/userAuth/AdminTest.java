package features.userAuth;

import features.productManagement.Camera;
import features.productManagement.Product;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import support.TestInput;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest {
    private Admin admin;

    @BeforeEach
    void setUp() {
        admin = new Admin("admin", "secret", 1, "USER");
    }

    @Test
    void banningUnknownUserDoesNotCrashOrRemoveExistingUser() throws Exception {
        Collection<User> users = new Collection<>();
        Customer customer = new Customer("amina", "secret", 0);
        users.addCollectable(customer);

        // Request a missing ID; trailing 3 permits a corrected menu to go back.
        try (TestInput ignored = new TestInput(admin, "2\n-1\n3\n")) {
            assertDoesNotThrow(() -> admin.adminDashBoardModeration(0, users));
        }

        assertEquals(1, users.getCollection().size());
        assertSame(customer, users.getCollection().get(0));
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void removingOrModifyingUnknownProductDoesNotCrash(int action) throws Exception {
        Collection<Product> products = new Collection<>();
        Camera camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        products.addCollectable(camera);

        try (TestInput ignored = new TestInput(admin, action + "\n-1\n5\n")) {
            assertDoesNotThrow(() -> admin.adminDashBoardProductManagement(0, products));
        }

        assertEquals(1, products.getCollection().size());
        assertSame(camera, products.getCollection().get(0));
    }
}
