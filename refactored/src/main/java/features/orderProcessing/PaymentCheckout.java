package features.orderProcessing;

import features.payment.Payment;
import features.utilityClasses.CustomRandomGenerator;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import features.trasnactionHistory.Order;
import features.userAuth.Customer;

import java.util.Scanner;

public class PaymentCheckout {

    private static final Scanner sc = new Scanner(System.in);

    public static void paymentMenu(Cart userCart, Customer customer) {
        paymentMenu(userCart, customer, sc);
    }

    public static void paymentMenu(Cart userCart, Customer customer, Scanner input) {
        System.out.println("Proceed to checkout? (yes/no)");
        String userChoice = input.nextLine();

        if (!userChoice.equalsIgnoreCase("yes")) {
            System.out.println("Transaction canceled. Returning to the main menu.");
            return;
        }

        float totalToPay = userCart.getTotalPrice();
        if (!hasEnoughStock(userCart) || !simulatePaymentValidation(totalToPay)) {
            System.out.println("Payment was not successful! Sorry for the inconvenience.");
            return;
        }

        Order order = new Order(userCart.getCartItems(), totalToPay, customer.getUserName());
        for (CartProduct item : userCart.items()) {
            Product product = item.getAssosiatedProduct();
            product.setProductQuantity(product.getProductQuantity() - item.getQuantityInCart());
        }

        customer.getCustomerTransactionHistory().addCollectable(order);
        userCart.clearCart();
        System.out.println("Payment successful! Thank you for your purchase.");
    }

    private static boolean simulatePaymentValidation(float totalToPay) {
        Payment.collectPaymentInformation();
        float[] amounts = {totalToPay, 0f};
        float[] probabilities = {0.5f, 0.5f};
        if (CustomRandomGenerator.generateNumber(amounts, probabilities) == 0f) {
            System.out.println("Not enough credit in your cc maybe try generating a promotion discount :D");
            return false;
        }
        return true;
    }

    private static boolean hasEnoughStock(Cart userCart) {
        for (CartProduct item : userCart.items()) {
            Product product = item.getAssosiatedProduct();
            if (item.getQuantityInCart() > product.getProductQuantity()) {
                System.out.println("Quantity in stock for " + product.getProductLabel()
                        + " is not sufficient");
                return false;
            }
        }
        return true;
    }
}
