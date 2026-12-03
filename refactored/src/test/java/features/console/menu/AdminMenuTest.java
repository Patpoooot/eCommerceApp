package features.console.menu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import features.console.product.CameraCategoryDefinition;
import features.console.product.ComputerCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Camera;
import features.productManagement.Product;
import features.userAuth.Admin;
import features.userAuth.User;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminMenuTest {

    @Test
    void goingBackFromModerationReturnsToWelcome() {
        // Open dashboard, enter moderation, go back, then log out.
        String output = runMenu("1\n1\n3\n2\n", new Collection<>());

        int firstWelcome = output.indexOf("Welcome back Admin");
        int moderation = output.indexOf("Dashboard/Moderation section");
        int secondWelcome = output.lastIndexOf("Welcome back Admin");

        assertTrue(firstWelcome >= 0, "The menu should start at Welcome");
        assertTrue(moderation > firstWelcome, "Moderation should open after Welcome");
        assertTrue(secondWelcome > moderation, "Back should return to Welcome");
    }

    @Test
    void unknownCategoryRepeatsProductManagementAndKeepsCatalogUnchanged() {
        Collection<Product> products = new Collection<>();
        Product existing = new Camera("Canon", "Camera", 0, 5, 300, "Canon", "50mm");
        products.addCollectable(existing);

        // Open dashboard, enter product management and add a product with an unknown category.
        // After the error, choose Back (5), then log out (2).
        String output = runMenu("""
                1
                2
                3
                Sample product
                Sample description
                0
                5
                250
                UNKNOWN
                5
                2
                """, products);

        int error = output.indexOf("Invalid category.");
        int repeatedOption = output.lastIndexOf("3) Add a new product");
        int welcome = output.lastIndexOf("Welcome back Admin");

        assertTrue(error >= 0, "The menu should report the unknown category");
        assertTrue(repeatedOption > error, "Product Management should offer its options again");
        assertTrue(welcome > repeatedOption, "Back should then return to Welcome");
        assertEquals(List.of(existing), products.getCollection());
    }

    private String runMenu(String answers, Collection<Product> products) {
        Admin admin = new Admin("admin", "test-password", 1, "PC");
        Collection<User> users = new Collection<>();
        users.addCollectable(admin);
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(),
                new CameraCategoryDefinition()));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        // Capture the screens and restore the console for the other tests.
        try (Scanner input = new Scanner(answers);
                PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);
            AdminMenu menu = new AdminMenu(admin, input, categories);

            assertTrue(menu.adminNavigation(0, users, products), "The admin should log out");
        } finally {
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }
}
