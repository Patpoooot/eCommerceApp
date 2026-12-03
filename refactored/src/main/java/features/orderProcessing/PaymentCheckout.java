package features.orderProcessing;

import features.payment.PaymentGateway;
import features.shoppingCart.Cart;
import features.userAuth.Customer;

import java.util.Scanner;

public class PaymentCheckout {

    public static void paymentMenu(Cart userCart, Customer customer,
            Scanner input, PaymentGateway gateway) {
        System.out.println("Proceed to checkout? (yes/no)");
        String userChoice = input.nextLine();

        if (!userChoice.equalsIgnoreCase("yes")) {
            System.out.println("Transaction canceled. Returning to the main menu.");
            return;
        }

        CheckoutService service = new CheckoutService(gateway);
        CheckoutService.Result result = service.checkout(userCart, customer);
        if (result.status() == CheckoutService.Status.SUCCESS) {
            System.out.println("Payment successful! Thank you for your purchase.");
            return;
        }
        if (result.status() == CheckoutService.Status.EMPTY_CART) {
            System.out.println("Your cart is empty. Add a product before checking out.");
            return;
        }
        if (result.status() == CheckoutService.Status.INSUFFICIENT_STOCK) {
            System.out.println("Quantity in stock for " + result.unavailableProductLabel()
                    + " is not sufficient");
        }
        System.out.println("Payment was not successful! Sorry for the inconvenience.");
    }
}
