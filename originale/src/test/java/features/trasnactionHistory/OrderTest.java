package features.trasnactionHistory;

import features.productManagement.Camera;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        Camera camera = new Camera("Canon", "Camera", 0, 10, 100,
                                   "Canon", "50mm");
        cart.addToCart(camera, 2);
    }

    @Test
    void orderKeepsItemsAfterCartIsCleared() {
        Order order = new Order(cart.getCartItems(),
                                cart.getTotalPrice(), "amina");

        cart.clearCart();

        // Clearing the active cart must not erase purchase history.
        assertEquals(1, order.getOrder().getCollection().size());
        assertEquals(2, order.getOrder().getCollection()
                             .get(0).getQuantityInCart());
    }

    @Test
    void laterCartQuantityChangeDoesNotChangeOrderQuantity() {
        Order order = new Order(cart.getCartItems(),
                                cart.getTotalPrice(), "amina");
        CartProduct cartItem = cart.getCartItems().getCollection().get(0);

        cartItem.incrementQuantityInCart(1);

        assertEquals(2, order.getOrder().getCollection()
                             .get(0).getQuantityInCart());
    }

    @Test
    void orderDescriptionContainsCustomerAndAmount() {
        Order order = new Order(cart.getCartItems(),
                                cart.getTotalPrice(), "amina");

        String description = order.toString();

        assertTrue(description.contains("Username: amina"));
        assertTrue(description.contains("Order Amount: $200.0"));
    }
}
