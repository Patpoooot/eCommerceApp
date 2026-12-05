package features.orderProcessing;

import features.payment.PaymentGateway;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.userAuth.Customer;
import features.utilityClasses.Collection;

import java.util.Scanner;

public class PaymentCheckout {

    public static void paymentMenu(Cart userCart, Customer customer,
            Scanner input, PaymentGateway gateway, Collection<Product> catalogue) {
        System.out.println("Proceed to checkout? (yes/no)");
        String userChoice = input.nextLine();

        if (!userChoice.equalsIgnoreCase("yes")) {
            System.out.println("Transaction canceled. Returning to the main menu.");
            return;
        }

        CheckoutService service = new CheckoutService(gateway, catalogue);
        CheckoutService.Result result = service.checkout(userCart, customer);
        switch (result.status()) {
            case SUCCESS -> System.out.println("Order placed successfully! Thank you for your purchase.");
            case EMPTY_CART -> System.out.println("Your cart is empty. Add a product before checking out.");
            case PRODUCT_REMOVED -> System.out.println(result.unavailableProductLabel()
                    + " is no longer for sale. Remove it from your cart to continue.");
            case INSUFFICIENT_STOCK -> System.out.println("Quantity in stock for "
                    + result.unavailableProductLabel() + " is not sufficient.");
            case PAYMENT_DECLINED -> System.out.println(
                    "Payment was not successful! Sorry for the inconvenience.");
        }
    }
}
