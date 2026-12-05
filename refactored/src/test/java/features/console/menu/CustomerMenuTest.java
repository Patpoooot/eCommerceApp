package features.console.menu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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
        Scanner sc = new Scanner(input);
        return new CustomerMenu(customer, cart, sc, () -> sc.nextLine());
    }

    private ShoppingMenu shoppingMenuWithInput(String input) {
        Scanner sc = new Scanner(input);
        return new ShoppingMenu(cart, sc, new RatingMenu(customer, sc));
    }

    @Test
    void navigationLetsCustomerViewRatingsThenAddToCart() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));
        String output = outputOf(() -> menuWithInput("1\n3\n1\n-1\n1\n1\n2\nyes\n4\n")
                .showNavigation(usersWithOmar(), products, categories));

        assertTrue(output.contains("Ratings for Canon"));
        assertEquals(2, cart.items().get(0).getQuantityInCart());
    }

    // 2 = change password; the scanner has no password line, so it must come from the password input.
    @Test
    void newPasswordIsTakenFromThePasswordInput() {
        new CustomerMenu(customer, cart, new Scanner("2\n"), () -> "hidden").showAccountSettings(usersWithOmar());

        assertEquals("hidden", customer.getUserPassword());
    }

    private String outputOf(Runnable screen) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            screen.run();
        } finally {
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    // 4 = log out straight away.
    @Test
    void welcomeShowsTheNameWithoutTheUserId() {
        String output = outputOf(() -> menuWithInput("4\n")
                .showNavigation(usersWithOmar(), products, new ProductCategoryRegistry(List.of(
                        new ComputerCategoryDefinition(), new CameraCategoryDefinition()))));

        assertTrue(output.contains("Welcome back Customer amina" + System.lineSeparator()), output);
    }

    // 3 = view all products, 1 = ratings of product 1, -1 = leave ratings, 0 = do not add to cart.
    @Test
    void ratingsAreShownInABox() {
        customer.rate(camera, 3, "good camera");
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        String output = outputOf(() -> menuWithInput("3\n1\n-1\n0\n").showShoppingPage(products, categories));

        assertTrue(output.contains("Ratings for Canon"), output);
        assertTrue(output.contains("|  amina"), output);
        assertTrue(output.contains("3 stars (satisfied)"), output);
        assertTrue(output.contains("|  good camera"), output);
    }

    // 3 = view all products, -1 = skip ratings, 0 = do not add to cart.
    @Test
    void productsAreListedInNumberedBoxes() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        String output = outputOf(() -> menuWithInput("3\n-1\n0\n").showShoppingPage(products, categories));

        assertTrue(output.contains("1. Canon"), output);
        assertTrue(output.contains("|  Brand: Canon"), output);
        assertTrue(output.contains("|  Price: $100.00"), output);
    }

    @Test
    void historyShowsEachOrderInABox() {
        buyOneCamera();

        String output = outputOf(() -> menuWithInput("no\n").showTransactionHistory(products));

        assertTrue(output.contains("Order "), output);
        assertTrue(output.contains("|  Customer: amina"), output);
        assertTrue(output.contains("Total paid:"), output);
        assertTrue(output.contains("$100.00"), output);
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
        new CheckoutService(amount -> true, products).checkout(cart, customer);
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

        assertEquals(0, menu.showCartInterface(products));
        assertTrue(customer.getCustomerTransactionHistory().getCollection().isEmpty());
    }

    @Test
    void checkoutWithMissingCardNumberReturnsToCartAndPreservesState() {
        cart.addToCart(camera, 2);

        // Confirm checkout, leave the card number empty, then exit the cart menu.
        try (Scanner input = new Scanner("2\nyes\n\n12/30\n123\n0\n")) {
            CustomerMenu menu = new CustomerMenu(customer, cart, input, () -> input.nextLine());
            assertEquals(0, menu.showCartInterface(products));
        }

        assertAll(
                () -> assertEquals(10, camera.getProductQuantity()),
                () -> assertEquals(1, cart.entryCount()),
                () -> assertEquals(2, cart.items().get(0).getQuantityInCart()),
                () -> assertTrue(customer.getCustomerTransactionHistory()
                        .getCollection().isEmpty()));
    }

    @Test
    void filterWithNoMatchesReturnsWithoutAskingForAProduct() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        String output = outputOf(() -> menuWithInput("2\n3\n200\n300\n")
                .showShoppingPage(products, categories));

        assertTrue(output.contains("No products match this filter."));
        assertFalse(output.contains("Enter a product number"));
        assertFalse(output.contains("Add to cart: choose an action"));
    }

    @Test
    void additionAboveRemainingStockIsReportedAndCartIsUnchanged() {
        cart.addToCart(camera, 6);
        // Add a product, product 1, quantity 6, confirm: 6 + 6 exceeds stock of 10.
        ShoppingMenu menu = shoppingMenuWithInput("1\n1\n6\nyes\n");

        int choice = menu.addToCartInterface(products);

        assertEquals(1, choice);
        assertEquals(6, cart.items().get(0).getQuantityInCart());
        assertEquals(600f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void zeroQuantityIsReportedAndNothingIsAdded() {
        ShoppingMenu menu = shoppingMenuWithInput("1\n1\n0\nyes\n");

        menu.addToCartInterface(products);

        assertEquals(0, cart.entryCount());
    }

    @Test
    void additionUpToRemainingStockIsAdded() {
        // Boundary: 6 + 4 fills the stock of 10 exactly.
        cart.addToCart(camera, 6);
        ShoppingMenu menu = shoppingMenuWithInput("1\n1\n4\nyes\n");

        menu.addToCartInterface(products);

        assertEquals(10, cart.items().get(0).getQuantityInCart());
        assertEquals(1000f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void answeringNoAddsNothing() {
        ShoppingMenu menu = shoppingMenuWithInput("1\n1\n2\nno\n");

        menu.addToCartInterface(products);

        assertEquals(0, cart.entryCount());
    }

    // 1 = search, "ano" is part of "Canon", -1 = skip ratings, 1 = add, product 1, quantity 2, confirm.
    @Test
    void searchByPartOfTheLabelListsMatchesToChooseFrom() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        String output = outputOf(() -> menuWithInput("1\nano\n-1\n1\n1\n2\nyes\n")
                .showShoppingPage(products, categories));

        assertTrue(output.contains("1. Canon"), output);
        assertEquals(2, cart.items().get(0).getQuantityInCart());
    }

    @Test
    void searchWithoutMatchSaysSo() {
        ProductCategoryRegistry categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));

        String output = outputOf(() -> menuWithInput("1\nnikon\n").showShoppingPage(products, categories));

        assertTrue(output.contains("No product label contains \"nikon\"."), output);
    }

    @Test
    void additionThatCannotSucceedIsRejectedBeforeConfirmation() {
        cart.addToCart(camera, 6);
        // No confirmation in the input: the menu must reject 6 + 6 before asking for one.
        ShoppingMenu menu = shoppingMenuWithInput("1\n1\n6\n");

        menu.addToCartInterface(products);

        assertEquals(6, cart.items().get(0).getQuantityInCart());
    }
}
