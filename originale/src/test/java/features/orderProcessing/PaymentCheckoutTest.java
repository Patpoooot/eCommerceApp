package features.orderProcessing;

import features.payment.Payment;
import features.productManagement.Camera;
import features.shoppingCart.Cart;
import features.userAuth.Customer;
import features.utilityClasses.CustomRandomGenerator;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import support.TestInput;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentCheckoutTest {
    private Cart cart;
    private Customer customer;
    private Camera camera;
    private TestInput input;
    private MockedStatic<Payment> payment;
    private MockedStatic<CustomRandomGenerator> credit;

    @BeforeEach
    void setUp() throws Exception {
        cart = new Cart();
        customer = new Customer("amina", "secret", 0);
        camera = new Camera("Canon", "Camera", 0, 10, 100,
                            "Canon", "50mm");
        cart.addToCart(camera, 2);

        // Confirm checkout automatically; replace payment input and random credit.
        input = new TestInput(PaymentCheckout.class, "yes\n");
        payment = mockStatic(Payment.class);
        credit = mockStatic(CustomRandomGenerator.class);
    }

    @AfterEach
    void tearDown() throws Exception {
        // Static mocks must be closed before another test creates them.
        if (credit != null) credit.close();
        if (payment != null) payment.close();
        if (input != null) input.close();
    }

    @Test
    void successfulPaymentUpdatesStockAndSavesOrder() {
        credit.when(() -> CustomRandomGenerator.generateNumber(
                any(float[].class), any(float[].class)))
              .thenReturn(200f);

        PaymentCheckout.paymentMenu(cart, customer);

        assertEquals(8, camera.getProductQuantity());
        assertTrue(cart.getCartItems().getCollection().isEmpty());
        assertEquals(0f, cart.getTotalPrice(), 0.001f);
        assertEquals(1, customer.getCustomerTransactionHistory()
                                .getCollection().size());
    }

    @Test
    void insufficientCreditPreservesStockAndCart() {
        credit.when(() -> CustomRandomGenerator.generateNumber(
                any(float[].class), any(float[].class)))
              .thenReturn(0f);

        PaymentCheckout.paymentMenu(cart, customer);

        assertEquals(1, cart.getCartItems().getCollection().size());
        assertTrue(customer.getCustomerTransactionHistory()
                           .getCollection().isEmpty());
        // A failed purchase must not consume inventory.
        assertEquals(10, camera.getProductQuantity());
    }

    @Test
    void insufficientStockRejectsBeforeCollectingPayment() {
        camera.setProductQuantity(1);

        PaymentCheckout.paymentMenu(cart, customer);

        assertEquals(1, camera.getProductQuantity());
        assertFalse(cart.getCartItems().getCollection().isEmpty());
        assertTrue(customer.getCustomerTransactionHistory()
                           .getCollection().isEmpty());
        payment.verifyNoInteractions();
        credit.verifyNoInteractions();
    }

    @Test
    void unavailableSecondProductDoesNotReduceFirstProductStock() {
        Camera unavailable = new Camera("Nikon", "Camera", 0, 0, 100,
                                        "Nikon", "35mm");
        cart.addToCart(unavailable, 1);

        PaymentCheckout.paymentMenu(cart, customer);

        assertTrue(customer.getCustomerTransactionHistory()
                           .getCollection().isEmpty());
        payment.verifyNoInteractions();
        // Validate the whole order before reducing any product's stock.
        assertEquals(10, camera.getProductQuantity());
    }

    @Test
    void invalidCardInformationCannotCreateAnOrderEvenWithEnoughCredit() throws Exception {
        // Run real card collection, while keeping only the credit outcome controlled.
        payment.close();
        payment = null;
        credit.when(() -> CustomRandomGenerator.generateNumber(
                any(float[].class), any(float[].class))).thenReturn(200f);

        try (TestInput ignored = new TestInput(Payment.class, "\n12/30\n123\n")) {
            PaymentCheckout.paymentMenu(cart, customer);
        }

        assertAll(
                () -> assertTrue(customer.getCustomerTransactionHistory()
                                         .getCollection().isEmpty()),
                () -> assertFalse(cart.getCartItems().getCollection().isEmpty()),
                () -> assertEquals(10, camera.getProductQuantity()));
    }

    @Test
    void negativeCartQuantityCannotIncreaseStockDuringCheckout() {
        cart.clearCart();
        cart.addToCart(camera, -2);
        credit.when(() -> CustomRandomGenerator.generateNumber(
                any(float[].class), any(float[].class))).thenReturn(0f);

        PaymentCheckout.paymentMenu(cart, customer);

        assertEquals(10, camera.getProductQuantity());
        assertTrue(customer.getCustomerTransactionHistory().getCollection().isEmpty());
    }
}
