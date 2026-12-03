package features.userAuth;

import java.util.List;
import java.util.Scanner;

import features.console.product.CameraCategoryDefinition;
import features.console.product.ComputerCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdminTest {

    @Test
    void navigationReadsTheGivenInput() {
        Admin admin = new Admin("omar", "secret", 1, "Computers");
        Collection<User> users = new Collection<>();
        users.addCollectable(admin);
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        // 2 = log out from the admin welcome page.
        boolean loggedOut = admin.adminNavigation(0, users, new Collection<Product>(), categories,
                new Scanner("2\n"));

        assertTrue(loggedOut);
    }
}
