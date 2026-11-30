package features.shoppingCart;

import features.productManagement.Camera;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import support.TestInput;

import static org.junit.jupiter.api.Assertions.*;

class CartTest {
    private Cart cart;
    private Camera product;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        product = new Camera("Canon", "Camera", 10, 20, 100,
                             "Canon", "50mm");
    }

    @Test
    void addingProductCalculatesTotal() {
        cart.addToCart(product, 2);

        assertEquals(1, cart.getCartItems().getCollection().size());
        assertEquals(180f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void repeatedProductUsesOneEntry() {
        cart.addToCart(product, 1);
        cart.addToCart(product, 2);

        CartProduct item = cart.getCartItems().getCollection().get(0);

        assertEquals(1, cart.getCartItems().getCollection().size());
        assertEquals(3, item.getQuantityInCart());
        assertEquals(270f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void cartTotalMatchesItsOnlyItem() {
        // The cart total and its single item's total must remain consistent.
        cart.addToCart(product, 1);
        cart.addToCart(product, 3);

        CartProduct item = cart.getCartItems().getCollection().get(0);

        assertEquals(cart.getTotalPrice(),
                     item.getTotalPrice(), 0.001f);
    }

    @Test
    void clearingCartRemovesItemsAndTotal() {
        cart.addToCart(product, 2);

        cart.clearCart();

        assertTrue(cart.getCartItems().getCollection().isEmpty());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void negativeAdditionIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> cart.addToCart(product, -2));
    }

    @Test
    void removingMoreThanAvailableDoesNotChangeCart() throws Exception {
        cart.addToCart(product, 2);

        // Cart menu: lower quantity, select item 1, try removing 5 of 2 units.
        try (TestInput ignored = new TestInput(cart, "2\n1\n5\n")) {
            assertDoesNotThrow(() -> cart.cartMenu());
        }

        assertAll(
                () -> assertEquals(2, cart.getCartItems().getCollection()
                                         .get(0).getQuantityInCart()),
                () -> assertEquals(180f, cart.getTotalPrice(), 0.001f));
    }

    @Test
    void removingOnlyItemAfterRepeatedAdditionLeavesZeroTotal() throws Exception {
        cart.addToCart(product, 1);
        cart.addToCart(product, 3);

        // Exercise actual removal through the public menu, not just item totals.
        try (TestInput ignored = new TestInput(cart, "3\n1\n")) {
            cart.cartMenu();
        }

        assertTrue(cart.getCartItems().getCollection().isEmpty());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
    }
}
