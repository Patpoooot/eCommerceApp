package features.console.menu;

import java.util.List;
import java.util.Scanner;

import features.console.product.CameraCategoryDefinition;
import features.console.product.ComputerCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Camera;
import features.productManagement.Product;
import features.userAuth.Admin;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ProductManagementMenuTest {
    private Camera camera;
    private Collection<Product> products;

    @BeforeEach
    void setUp() {
        camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        products = new Collection<>();
        products.addCollectable(camera);
    }

    private ProductManagementMenu menuWithInput(String input) {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));
        return new ProductManagementMenu(new Admin("admin", "secret", 1, "PRODUCT"), new Scanner(input), categories);
    }

    // 2 = remove a product, 4 = modify a product; then an ID no product has.
    @ParameterizedTest
    @ValueSource(ints = {2, 4})
    void removingOrModifyingUnknownProductKeepsTheCatalogue(int action) {
        menuWithInput(action + "\n-1\n").adminDashBoardProductManagement(products);

        assertEquals(1, products.getCollection().size());
        assertTrue(camera == products.getCollection().get(0));
    }

    @Test
    void removingKnownProductRemovesIt() {
        menuWithInput("2\n" + camera.getProductID() + "\n").adminDashBoardProductManagement(products);

        assertTrue(products.getCollection().isEmpty());
    }

    // 4 = modify, the camera's ID, 1 = change price, then the new price.
    @Test
    void modifyingPriceReadsTheMenuInput() {
        menuWithInput("4\n" + camera.getProductID() + "\n1\n250\n").adminDashBoardProductManagement(products);

        assertEquals(250f, camera.getProductPrice(), 0.001f);
    }

    // 5 = change label; a label with spaces must be read as one line.
    @Test
    void modifyingLabelReadsTheWholeLine() {
        menuWithInput("4\n" + camera.getProductID() + "\n5\nCanon EOS R\n").adminDashBoardProductManagement(products);

        assertEquals("Canon EOS R", camera.getProductLabel());
    }

    // 9 is not an edit option, so the menu asks again; 2 = change quantity.
    @Test
    void invalidEditChoiceAsksAgain() {
        menuWithInput("4\n" + camera.getProductID() + "\n9\n2\n3\n").adminDashBoardProductManagement(products);

        assertEquals(3, camera.getProductQuantity());
    }
}
