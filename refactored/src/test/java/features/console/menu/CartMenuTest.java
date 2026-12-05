package features.console.menu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

import features.productManagement.Camera;
import features.shoppingCart.Cart;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CartMenuTest {
    private Cart cart;
    private Camera product;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        product = new Camera("Canon", "Camera", 10, 20, 100, "Canon", "50mm");
    }

    private String outputOf(CartMenu menu) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            menu.show();
        } finally {
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    // 10% off 100 gives 90 per unit in the cart; the catalogue price of 100 must not appear.
    @Test
    void cartIsShownInABoxWithTheCartPrice() {
        cart.addToCart(product, 2);

        String output = outputOf(new CartMenu(cart, new Scanner("0\n")));

        assertTrue(output.contains("Your cart"), output);
        assertTrue(output.contains("|   1. Canon"), output);
        assertTrue(output.contains("x2"), output);
        assertTrue(output.contains("$90.00"), output);
        assertTrue(output.contains("$180.00"), output);
        assertFalse(output.contains("100"), output);
    }

    @Test
    void emptyCartSaysSo() {
        String output = outputOf(new CartMenu(cart, new Scanner("0\n")));

        assertTrue(output.contains("|  Your cart is empty."), output);
    }

    @Test
    void invalidRemovalIsReportedAndCartIsUnchanged() {
        cart.addToCart(product, 2);
        // Lower quantity, select item 1, try removing 5 of 2 units.
        CartMenu menu = new CartMenu(cart, new Scanner("2\n1\n5\n"));

        int choice = menu.show();

        assertEquals(2, choice);
        assertEquals(2, cart.items().get(0).getQuantityInCart());
        assertEquals(180f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void removingOnlyItemLeavesEmptyCartAndZeroTotal() {
        cart.addToCart(product, 1);
        cart.addToCart(product, 3);
        // Remove product, select item 1.
        CartMenu menu = new CartMenu(cart, new Scanner("3\n1\n"));

        menu.show();

        assertEquals(0, cart.entryCount());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void unknownProductNumberIsReportedAndCartIsUnchanged() {
        cart.addToCart(product, 1);
        // Remove product, select item 9, which does not exist.
        CartMenu menu = new CartMenu(cart, new Scanner("3\n9\n"));

        menu.show();

        assertEquals(1, cart.entryCount());
        assertEquals(90f, cart.getTotalPrice(), 0.001f);
    }
}
