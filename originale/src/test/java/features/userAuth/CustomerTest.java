package features.userAuth;

import features.productManagement.Camera;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.utilityClasses.Collection;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.TestInput;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {
    private Customer customer;
    private Camera camera;
    private Cart cart;

    @BeforeEach
    void setUp() throws Exception {
        customer = new Customer("amina", "secret", 0);
        camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        // Inspect the real customer cart; the application provides no getter.
        Field field = Customer.class.getDeclaredField("customerCart");
        field.setAccessible(true);
        cart = (Cart) field.get(customer);
    }

    @Test
    void catalogueAdditionCannotExceedStockAcrossRepeatedRequests() throws Exception {
        Collection<Product> products = new Collection<>();
        products.addCollectable(camera);
        cart.addToCart(camera, 6);

        try (TestInput ignored = new TestInput(customer, "1\n1\n6\nyes\n")) {
            customer.addToCartInterface(products);
        }

        assertEquals(6, cart.getCartItems().getCollection().get(0).getQuantityInCart());
    }

    @Test
    void singleProductAdditionCannotExceedStockAcrossRepeatedRequests() throws Exception {
        cart.addToCart(camera, 6);

        // Six already in the cart plus six requested exceeds stock of ten.
        try (TestInput ignored = new TestInput(customer, "1\n1\n6\nyes\n")) {
            customer.addToCartInterface(camera);
        }

        assertEquals(6, cart.getCartItems().getCollection().get(0).getQuantityInCart());
    }

    @Test
    void removingLastItemAfterDiscountLeavesZeroTotal() throws Exception {
        cart.addToCart(camera, 1);
        customer.applyDiscount(0.5f);
        assertEquals(50f, cart.getTotalPrice(), 0.001f);

        try (TestInput ignored = new TestInput(cart, "3\n1\n")) {
            cart.cartMenu();
        }

        assertTrue(cart.getCartItems().getCollection().isEmpty());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
    }
}
