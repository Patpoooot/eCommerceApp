package features.orderProcessing;

import features.productManagement.Camera;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import features.userAuth.Customer;
import features.utilityClasses.Collection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class CheckoutServiceTest {
    private Customer customer;
    private Cart cart;
    private Camera first;
    private Collection<Product> catalogue;

    @BeforeEach
    void setUp() {
        customer = new Customer("amina", "test-password", 0);
        cart = new Cart();
        first = new Camera("Canon", "Camera", 10, 10, 100, "Canon", "50mm");
        catalogue = new Collection<>();
        catalogue.addCollectable(first);
        cart.addToCart(first, 2);
    }

    @Test
    void unavailableSecondProductDoesNotReduceFirstProductStock() {
        Camera second = new Camera("Nikon", "Camera", 0, 10, 100, "Nikon", "35mm");
        catalogue.addCollectable(second);
        cart.addToCart(second, 2);

        // The stock changes after the customer adds the Nikon to the cart.
        second.setProductQuantity(1);

        CheckoutService service = new CheckoutService(
                amount -> fail("Insufficient stock must stop checkout before payment"), catalogue);
        CheckoutService.Result result = service.checkout(cart, customer);

        assertAll(
                () -> assertEquals(CheckoutService.Status.INSUFFICIENT_STOCK, result.status()),
                () -> assertEquals("Nikon", result.unavailableProductLabel()),
                () -> assertEquals(10, first.getProductQuantity(),
                        "A rejected checkout must preserve the first product's stock"),
                () -> assertEquals(1, second.getProductQuantity()),
                () -> assertEquals(List.of(2, 2), cart.items().stream()
                        .map(CartProduct::getQuantityInCart)
                        .toList()),
                () -> assertTrue(customer.getCustomerTransactionHistory()
                        .getCollection().isEmpty())
        );
    }

    @Test
    void declinedPaymentPreservesStockCartAndHistory() {
        List<Float> requestedAmounts = new ArrayList<>();

        CheckoutService service = new CheckoutService(amount -> {
            requestedAmounts.add(amount);
            return false;
        }, catalogue);
        CheckoutService.Result result = service.checkout(cart, customer);

        assertAll(
                () -> assertEquals(CheckoutService.Status.PAYMENT_DECLINED, result.status()),
                () -> assertEquals(List.of(180f), requestedAmounts),
                () -> assertEquals(10, first.getProductQuantity()),
                () -> assertEquals(1, cart.entryCount()),
                () -> assertEquals(2, cart.items().get(0).getQuantityInCart()),
                () -> assertEquals(180f, cart.getTotalPrice(), 0.001f),
                () -> assertTrue(customer.getCustomerTransactionHistory()
                        .getCollection().isEmpty()));
    }

    @Test
    void approvedPaymentChargesOnceAndRecordsOneOrder() {
        List<Float> chargedAmounts = new ArrayList<>();
        float payableTotal = cart.getTotalPrice();

        CheckoutService service = new CheckoutService(amount -> {
            chargedAmounts.add(amount);
            return true;
        }, catalogue);
        CheckoutService.Result result = service.checkout(cart, customer);

        assertAll(
                () -> assertEquals(CheckoutService.Status.SUCCESS, result.status()),
                () -> assertEquals(List.of(payableTotal), chargedAmounts),
                () -> assertEquals(8, first.getProductQuantity()),
                () -> assertEquals(1, customer.getCustomerTransactionHistory()
                        .getCollection().size()),
                () -> assertTrue(cart.items().isEmpty()),
                () -> assertEquals(0f, cart.getTotalPrice(), 0.001f));
    }

    @Test
    void removedProductStopsCheckoutBeforePayment() {
        CheckoutService service = new CheckoutService(
                amount -> fail("A removed product must stop checkout before payment"), catalogue);
        catalogue.removeCollectable(first);

        CheckoutService.Result result = service.checkout(cart, customer);

        assertAll(
                () -> assertEquals(CheckoutService.Status.PRODUCT_REMOVED, result.status()),
                () -> assertEquals("Canon", result.unavailableProductLabel()),
                () -> assertEquals(10, first.getProductQuantity()),
                () -> assertEquals(2, cart.items().get(0).getQuantityInCart()),
                () -> assertTrue(customer.getCustomerTransactionHistory().getCollection().isEmpty()));
    }

    @Test
    void fullyDiscountedProductCompletesWithoutPayment() {
        cart.clearCart();
        first.setProductDiscountPercent(100);
        cart.addToCart(first, 2);
        CheckoutService service = new CheckoutService(
                amount -> fail("A free order must skip payment"), catalogue);

        CheckoutService.Result result = service.checkout(cart, customer);

        var orders = customer.getCustomerTransactionHistory().getCollection();
        assertAll(
                () -> assertEquals(CheckoutService.Status.SUCCESS, result.status()),
                () -> assertEquals(8, first.getProductQuantity()),
                () -> assertTrue(cart.items().isEmpty()),
                () -> assertEquals(1, orders.size()),
                () -> assertEquals(0f, orders.get(0).getOrderAmount()));
    }

    @Test
    void emptyCartStopsCheckoutBeforePayment() {
        Cart emptyCart = new Cart();
        CheckoutService service = new CheckoutService(
                amount -> fail("An empty cart must stop checkout before payment"), catalogue);

        CheckoutService.Result result = service.checkout(emptyCart, customer);

        assertEquals(CheckoutService.Status.EMPTY_CART, result.status());
        assertTrue(customer.getCustomerTransactionHistory().getCollection().isEmpty());
    }

}
