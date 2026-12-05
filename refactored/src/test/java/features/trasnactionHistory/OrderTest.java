package features.trasnactionHistory;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import features.productManagement.Camera;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {
    private Cart cart;
    private Camera camera;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        cart.addToCart(camera, 2);
    }

    private Order placeOrder() {
        return new Order(cart.items(), cart.getTotalPrice(), "amina");
    }

    @Test
    void orderKeepsItemsAfterCartIsCleared() {
        Order order = placeOrder();

        cart.clearCart();

        assertEquals(1, order.getLines().size());
        assertEquals(2, order.getLines().get(0).getQuantity());
    }

    @Test
    void laterCartQuantityChangeDoesNotChangeOrderQuantity() {
        Order order = placeOrder();
        CartProduct cartItem = cart.items().get(0);

        cartItem.incrementQuantityInCart(1);

        assertEquals(2, order.getLines().get(0).getQuantity());
    }

    @Test
    void orderDescriptionContainsCustomerAndAmount() {
        String description = placeOrder().toString();

        assertTrue(description.contains("Username: amina"));
        assertTrue(description.contains("Order Amount: $200.0"));
    }

    @Test
    void laterCatalogueChangesDoNotChangeThePastOrder() {
        Order order = placeOrder();

        camera.setProductLabel("Renamed");
        camera.setProductPrice(999);

        OrderLine line = order.getLines().get(0);
        assertEquals("Canon", line.getLabel());
        assertEquals(100f, line.getUnitPrice(), 0.001f);
        assertTrue(order.toString().contains("Canon"));
    }

    // The price rises after the camera entered the cart; the order keeps the cart's price.
    @Test
    void orderLineKeepsThePriceFromTheCart() {
        camera.setProductPrice(150);

        OrderLine line = placeOrder().getLines().get(0);

        assertEquals(100f, line.getUnitPrice(), 0.001f);
        assertEquals(200f, line.getLineTotal(), 0.001f);
    }

    @Test
    void descriptionListsItemsUnderTheHeaderWithoutPrinting() {
        Order order = placeOrder();
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        String description;
        System.setOut(new PrintStream(printed));
        try {
            description = order.toString();
        } finally {
            System.setOut(originalOut);
        }

        assertEquals("", printed.toString());
        assertTrue(description.indexOf("Order ID") < description.indexOf("Canon"));
    }
}
