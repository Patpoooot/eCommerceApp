package features.shoppingCart;

import features.productManagement.Camera;
import features.promotions.PercentageDiscount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

// Regression tests for the fixed cart bugs (ported from originale CartTest and CustomerTest).
class CartTest {
    private Cart cart;
    private Camera product;

    @BeforeEach
    void setUp() {
        cart = new Cart();
        // Price 100, 10% off, 20 units in stock: unit price in the cart is 90.
        product = new Camera("Canon", "Camera", 10, 20, 100, "Canon", "50mm");
    }

    @Test
    void addingProductCalculatesTotal() {
        cart.addToCart(product, 2);

        assertEquals(1, cart.entryCount());
        assertEquals(180f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void repeatedProductUsesOneEntry() {
        cart.addToCart(product, 1);
        cart.addToCart(product, 2);

        assertEquals(1, cart.entryCount());
        assertEquals(3, cart.items().get(0).getQuantityInCart());
        assertEquals(270f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void cartTotalMatchesItsOnlyItem() {
        cart.addToCart(product, 1);
        cart.addToCart(product, 3);

        assertEquals(cart.items().get(0).getTotalPrice(), cart.getTotalPrice(), 0.001f);
    }

    @Test
    void clearingCartRemovesItemsAndTotal() {
        cart.addToCart(product, 2);

        cart.clearCart();

        assertEquals(0, cart.entryCount());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
    }

    @ParameterizedTest
    @ValueSource(ints = {-2, 0})
    void nonPositiveAdditionIsRejected(int quantity) {
        assertThrows(IllegalArgumentException.class,
                () -> cart.addToCart(product, quantity));
        assertEquals(0, cart.entryCount());
    }

    @Test
    void additionCannotExceedStockAcrossRepeatedRequests() {
        // Stock of 10: six already in the cart plus six more is too many.
        Camera camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        cart.addToCart(camera, 6);

        assertThrows(IllegalArgumentException.class, () -> cart.addToCart(camera, 6));
        assertEquals(6, cart.items().get(0).getQuantityInCart());
        assertEquals(600f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void additionUpToExactStockIsAllowed() {
        // Boundary: six plus four fills the stock of 10 exactly.
        Camera camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        cart.addToCart(camera, 6);

        cart.addToCart(camera, 4);

        assertEquals(10, cart.items().get(0).getQuantityInCart());
        assertEquals(1000f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void decreasingQuantityKeepsTotalsConsistent() {
        cart.addToCart(product, 4);

        cart.decreaseQuantity(product.getProductID(), 1);

        assertEquals(3, cart.items().get(0).getQuantityInCart());
        assertEquals(270f, cart.getTotalPrice(), 0.001f);
        assertEquals(cart.items().get(0).getTotalPrice(), cart.getTotalPrice(), 0.001f);
    }

    @Test
    void removingMoreThanAvailableDoesNotChangeCart() {
        cart.addToCart(product, 2);

        assertThrows(IllegalArgumentException.class,
                () -> cart.decreaseQuantity(product.getProductID(), 5));
        assertEquals(2, cart.items().get(0).getQuantityInCart());
        assertEquals(180f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void removingOnlyItemAfterRepeatedAdditionLeavesZeroTotal() {
        cart.addToCart(product, 1);
        cart.addToCart(product, 3);

        cart.removeProduct(product.getProductID());

        assertEquals(0, cart.entryCount());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
    }

    // Phase 3: totals are computed from the items, and the discount strategy is kept.

    @Test
    void subtotalIgnoresDiscountAndTotalAppliesIt() {
        cart.addToCart(product, 2);

        cart.setDiscountStrategy(new PercentageDiscount(0.5f));

        assertEquals(180f, cart.getSubtotal(), 0.001f);
        assertEquals(90f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void discountIsKeptWhenAnItemIsAdded() {
        cart.addToCart(product, 1);
        cart.setDiscountStrategy(new PercentageDiscount(0.5f));

        cart.addToCart(product, 1);

        assertEquals(90f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void discountIsKeptWhenQuantityIsLowered() {
        cart.addToCart(product, 2);
        cart.setDiscountStrategy(new PercentageDiscount(0.5f));

        cart.decreaseQuantity(product.getProductID(), 1);

        assertEquals(45f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void removingLastItemAfterDiscountLeavesZeroTotal() {
        // Ported from originale CustomerTest.
        Camera camera = new Camera("Canon", "Camera", 0, 10, 100, "Canon", "50mm");
        cart.addToCart(camera, 1);
        cart.setDiscountStrategy(new PercentageDiscount(0.5f));
        assertEquals(50f, cart.getTotalPrice(), 0.001f);

        cart.removeProduct(camera.getProductID());

        assertEquals(0, cart.entryCount());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void discountChosenOnEmptyCartAppliesToLaterItems() {
        cart.setDiscountStrategy(new PercentageDiscount(0.5f));

        cart.addToCart(product, 2);

        assertEquals(90f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void clearingCartAlsoRemovesDiscount() {
        cart.addToCart(product, 1);
        cart.setDiscountStrategy(new PercentageDiscount(0.5f));

        cart.clearCart();
        cart.addToCart(product, 1);

        assertEquals(90f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void betterDiscountOfferReplacesCurrentOne() {
        cart.addToCart(product, 2);
        cart.offerDiscount(new PercentageDiscount(0.15f));

        boolean applied = cart.offerDiscount(new PercentageDiscount(0.5f));

        assertTrue(applied);
        assertEquals(90f, cart.getTotalPrice(), 0.001f);
    }

    @ParameterizedTest
    @ValueSource(floats = {0f, 0.15f, 0.5f})
    void weakerOrEqualDiscountOfferKeepsCurrentOne(float offeredRate) {
        cart.addToCart(product, 2);
        cart.offerDiscount(new PercentageDiscount(0.5f));

        boolean applied = cart.offerDiscount(new PercentageDiscount(offeredRate));

        assertFalse(applied);
        assertEquals(90f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void zeroDiscountOfferOnUndiscountedCartChangesNothing() {
        cart.addToCart(product, 2);

        boolean applied = cart.offerDiscount(new PercentageDiscount(0f));

        assertFalse(applied);
        assertEquals(180f, cart.getTotalPrice(), 0.001f);
    }

    @Test
    void unknownProductIsRejected() {
        cart.addToCart(product, 1);

        assertThrows(IllegalArgumentException.class, () -> cart.removeProduct(-1));
        assertEquals(1, cart.entryCount());
    }
}
