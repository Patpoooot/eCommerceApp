package features.console.menu;

import java.util.List;
import java.util.Scanner;

import features.console.product.CameraCategoryDefinition;
import features.console.product.ComputerCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.orderProcessing.CheckoutService;
import features.productManagement.Camera;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.userAuth.Customer;
import features.userAuth.User;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerMenuTest {
    private Customer customer;
    private Cart cart;
    private Camera camera;
    private Collection<Product> products;

    @BeforeEach
    void setUp() {
        customer = new Customer("amina", "secret", 0);
        cart = new Cart();
        // Price 100, no discount, 10 units in stock.
        camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        products = new Collection<>();
        products.addCollectable(camera);
    }

    private CustomerMenu menuWithInput(String input) {
        return new CustomerMenu(customer, cart, new Scanner(input));
    }

    private Collection<User> usersWithOmar() {
        Collection<User> users = new Collection<>();
        users.addCollectable(new Customer("omar", "pw", 0));
        users.addCollectable(customer);
        return users;
    }

    @Test
    void accountSettingsChangePasswordFromTheGivenInput() {
        // 2 = change password, then the new password.
        menuWithInput("2\nnewpass\n").showAccountSettings(usersWithOmar());

        assertEquals("newpass", customer.getUserPassword());
    }

    @Test
    void accountSettingsRejectTakenUsername() {
        // 1 = change username, then a name another account already uses.
        menuWithInput("1\nomar\n").showAccountSettings(usersWithOmar());

        assertEquals("amina", customer.getUserName());
    }

    @Test
    void accountSettingsAcceptFreeUsername() {
        menuWithInput("1\nsara\n").showAccountSettings(usersWithOmar());

        assertEquals("sara", customer.getUserName());
    }

    private void buyOneCamera() {
        cart.addToCart(camera, 1);
        new CheckoutService(amount -> true).checkout(cart, customer);
    }

    @Test
    void navigationOpensAccountSettingsThenLogsOut() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));
        // 3 = account settings, 2 = change password, new password, 4 = log out.
        menuWithInput("3\n2\nnewpass\n4\n").showNavigation(usersWithOmar(), products, categories);

        assertEquals("newpass", customer.getUserPassword());
    }

    // 9 is not a shopping option, so the page asks again; 4 = go back.
    @Test
    void shoppingPageAsksAgainAfterAnInvalidChoice() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        assertEquals(4, menuWithInput("9\n4\n").showShoppingPage(products, categories));
    }

    @Test
    void historyLetsCustomerRateAPurchasedProduct() {
        buyOneCamera();

        // Rate the camera: yes, 3 stars, feedback.
        menuWithInput("yes\n3\nGreat\n").showTransactionHistory(products);

        assertEquals(1, camera.getCustomerRatings().getCollection().size());
        assertEquals(3f, camera.getAverageOfStars(), 0.001f);
    }

    @Test
    void historySkipsRatingForAProductNoLongerSold() {
        buyOneCamera();
        products.removeCollectable(camera);

        // No input: the menu must not ask "Do you want to leave a rating".
        menuWithInput("").showTransactionHistory(products);

        assertTrue(camera.getCustomerRatings().getCollection().isEmpty());
    }

    @Test
    void historyRejectsInvalidRatingBeforeAskingForFeedback() {
        buyOneCamera();

        // 5 stars is invalid; no feedback line in the input.
        menuWithInput("yes\n5\n").showTransactionHistory(products);

        assertTrue(camera.getCustomerRatings().getCollection().isEmpty());
    }

    @Test
    void checkoutWithEmptyCartDoesNotAskForCardDetails() {
        // Checkout, confirm, then exit: no card details in the input.
        CustomerMenu menu = menuWithInput("2\nyes\n0\n");

        assertEquals(0, menu.showCartInterface());
        assertTrue(customer.getCustomerTransactionHistory().getCollection().isEmpty());
    }

    @Test
    void checkoutWithMissingCardNumberReturnsToCartAndPreservesState() {
        cart.addToCart(camera, 2);

        // Confirm checkout, leave the card number empty, then exit the cart menu.
        try (Scanner input = new Scanner("2\nyes\n\n12/30\n123\n0\n")) {
            CustomerMenu menu = new CustomerMenu(customer, cart, input);
            assertEquals(0, menu.showCartInterface());
        }

        assertAll(
                () -> assertEquals(10, camera.getProductQuantity()),
                () -> assertEquals(1, cart.entryCount()),
                () -> assertEquals(2, cart.items().get(0).getQuantityInCart()),
                () -> assertTrue(customer.getCustomerTransactionHistory()
                        .getCollection().isEmpty()));
    }

    @Test
    void additionAboveRemainingStockIsReportedAndCartIsUnchanged() {
        cart.addToCart(camera, 6);
        // Add a product, product 1, quantity 6, confirm: 6 + 6 exceeds stock of 10.
        CustomerMenu menu = menuWithInput("1\n1\n6\nyes\n");

        int choice = menu.addToCartInterface(products);

        assertEquals(1, choice);
        assertEquals(6, cart.items().get(0).getQuantityInCart());
        assertEquals(600f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void zeroQuantityIsReportedAndNothingIsAdded() {
        CustomerMenu menu = menuWithInput("1\n1\n0\nyes\n");

        menu.addToCartInterface(products);

        assertEquals(0, cart.entryCount());
    }

    @Test
    void additionUpToRemainingStockIsAdded() {
        // Boundary: 6 + 4 fills the stock of 10 exactly.
        cart.addToCart(camera, 6);
        CustomerMenu menu = menuWithInput("1\n1\n4\nyes\n");

        menu.addToCartInterface(products);

        assertEquals(10, cart.items().get(0).getQuantityInCart());
        assertEquals(1000f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void answeringNoAddsNothing() {
        CustomerMenu menu = menuWithInput("1\n1\n2\nno\n");

        menu.addToCartInterface(products);

        assertEquals(0, cart.entryCount());
    }

    @Test
    void singleProductAdditionAboveRemainingStockIsReportedAndCartIsUnchanged() {
        cart.addToCart(camera, 6);
        // Same dialog for a searched product: the product number is asked but not used.
        CustomerMenu menu = menuWithInput("1\n1\n6\nyes\n");

        int choice = menu.addToCartInterface(camera);

        assertEquals(1, choice);
        assertEquals(6, cart.items().get(0).getQuantityInCart());
        assertEquals(600f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void additionThatCannotSucceedIsRejectedBeforeConfirmation() {
        cart.addToCart(camera, 6);
        // No confirmation in the input: the menu must reject 6 + 6 before asking for one.
        CustomerMenu menu = menuWithInput("1\n1\n6\n");

        menu.addToCartInterface(products);

        assertEquals(6, cart.items().get(0).getQuantityInCart());
    }
}
