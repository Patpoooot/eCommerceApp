package features.orderProcessing;

import features.payment.PaymentGateway;
import features.productManagement.Camera;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import features.userAuth.Customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class PaymentCheckoutTest {
    private Customer customer;
    private Cart cart;
    private Camera first;

    @BeforeEach
    void setUp() {
        customer = new Customer("amina", "test-password", 0);
        cart = new Cart();
        first = new Camera("Canon", "Camera", 10, 10, 100, "Canon", "50mm");
        cart.addToCart(first, 2);
    }

    @Test
    void unavailableSecondProductDoesNotReduceFirstProductStock() {
        Camera second = new Camera("Nikon", "Camera", 0, 10, 100, "Nikon", "35mm");
        cart.addToCart(second, 2);

        // The stock changes after the customer adds the Nikon to the cart.
        second.setProductQuantity(1);

        confirmCheckout(
                amount -> fail("Insufficient stock must stop checkout before payment"));

        assertAll(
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

    private void confirmCheckout(PaymentGateway gateway) {
        try (Scanner input = new Scanner("yes\n")) {
            PaymentCheckout.paymentMenu(cart, customer, input, gateway);
        }
    }
}
