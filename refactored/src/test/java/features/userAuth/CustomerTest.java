package features.userAuth;

import java.util.List;
import java.util.Scanner;

import features.console.product.CameraCategoryDefinition;
import features.console.product.ComputerCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// Messages shown after the customer generates a discount.
class CustomerTest {
    private Customer customer;

    @BeforeEach
    void setUp() {
        customer = new Customer("amina", "secret", 0);
    }

    @Test
    void zeroDiscountSaysNoDiscountThisTime() {
        assertEquals("No discount this time.", customer.applyDiscount(0f));
    }

    @Test
    void zeroDiscountSaysNoDiscountEvenWhenOneIsKept() {
        customer.applyDiscount(0.20f);

        assertEquals("No discount this time.", customer.applyDiscount(0f));
    }

    @Test
    void appliedDiscountShowsWholePercent() {
        assertEquals("Discount of 15% applied successfully!", customer.applyDiscount(0.15f));
    }

    @Test
    void weakerDiscountKeepsCurrentOne() {
        customer.applyDiscount(0.50f);

        assertEquals("Discount of 15% is not better than your current discount. Keeping the current one.",
                customer.applyDiscount(0.15f));
    }

    @Test
    void navigationReadsTheGivenInput() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        // 4 = log out from the customer welcome page.
        boolean loggedOut = customer.customerNavigation(0, new Collection<Product>(), categories,
                new Scanner("4\n"));

        assertTrue(loggedOut);
    }
}
