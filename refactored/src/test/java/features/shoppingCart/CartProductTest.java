package features.shoppingCart;

import features.productManagement.Camera;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

// Regression tests for the fixed quantity and price bugs (ported from originale).
class CartProductTest {
    private Camera product;

    @BeforeEach
    void setUp() {
        // A price of 100 with 10% off gives a unit price of 90.
        product = new Camera("Canon", "Camera", 10, 20, 100, "Canon", "50mm");
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 90", "3, 270"})
    void constructorCalculatesDiscountedTotal(int quantity, float expected) {
        CartProduct item = new CartProduct(product, quantity);

        assertEquals(quantity, item.getQuantityInCart());
        assertEquals(expected, item.getTotalPrice(), 0.001f);
    }

    @ParameterizedTest
    @CsvSource({"1, 180", "3, 360"})
    void incrementUpdatesQuantityAndTotal(int added, float expected) {
        CartProduct item = new CartProduct(product, 1);

        item.incrementQuantityInCart(added);

        assertEquals(1 + added, item.getQuantityInCart());
        assertEquals(expected, item.getTotalPrice(), 0.001f);
    }

    @Test
    void decrementUpdatesQuantityAndTotal() {
        // Removing one of four units must subtract 90, not 270.
        CartProduct item = new CartProduct(product, 4);

        item.decrementQuantityInCart(1, new Collection<>());

        assertEquals(3, item.getQuantityInCart());
        assertEquals(270f, item.getTotalPrice(), 0.001f);
    }

    @Test
    void decrementToZeroRemovesItem() {
        Collection<CartProduct> items = new Collection<>();
        CartProduct item = new CartProduct(product, 1);
        items.addCollectable(item);

        item.decrementQuantityInCart(1, items);

        assertTrue(items.getCollection().isEmpty());
    }

    @Test
    void removingEveryUnitIsAllowed() {
        // Boundary: removing exactly the quantity in the cart.
        Collection<CartProduct> items = new Collection<>();
        CartProduct item = new CartProduct(product, 2);
        items.addCollectable(item);

        item.decrementQuantityInCart(2, items);

        assertEquals(0, item.getQuantityInCart());
        assertEquals(0f, item.getTotalPrice(), 0.001f);
        assertTrue(items.getCollection().isEmpty());
    }

    @Test
    void unitPriceIsCapturedWhenItemEntersCart() {
        // Agreed rule: a later catalogue change does not reprice the cart line.
        CartProduct item = new CartProduct(product, 1);
        product.setProductPrice(200);

        item.incrementQuantityInCart(1);

        assertEquals(180f, item.getTotalPrice(), 0.001f);
    }

    @Test
    void negativeInitialQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CartProduct(product, -2));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void nonPositiveIncrementIsRejected(int added) {
        CartProduct item = new CartProduct(product, 2);

        assertThrows(IllegalArgumentException.class,
                () -> item.incrementQuantityInCart(added));
        assertEquals(2, item.getQuantityInCart());
        assertEquals(180f, item.getTotalPrice(), 0.001f);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 3, 5})
    void invalidRemovalQuantityIsRejected(int removed) {
        // Reject non-positive removals and removals larger than the cart quantity.
        CartProduct item = new CartProduct(product, 2);

        assertThrows(IllegalArgumentException.class,
                () -> item.decrementQuantityInCart(removed, new Collection<>()));
        assertEquals(2, item.getQuantityInCart());
        assertEquals(180f, item.getTotalPrice(), 0.001f);
    }
}
