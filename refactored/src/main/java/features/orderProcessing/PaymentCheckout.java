package features.orderProcessing;

import features.payment.PaymentGateway;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import features.trasnactionHistory.Order;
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

        float totalToPay = userCart.getTotalPrice();
        if (!hasEnoughStock(userCart) || !gateway.pay(totalToPay)) {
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
