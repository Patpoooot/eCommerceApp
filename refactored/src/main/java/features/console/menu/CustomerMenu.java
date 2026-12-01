package features.console.menu;
import features.userAuth.Customer;
import java.util.Scanner;
import features.orderProcessing.PaymentCheckout;
import features.shoppingCart.Cart;
import features.console.menu.CartMenu;
public class CustomerMenu {
    private final Customer customer;
    private final Cart customerCart;
    private final Scanner sc;
    public CustomerMenu(Customer customer, Cart customerCart, Scanner sc) {
        this.customer = customer; this.customerCart = customerCart; this.sc = sc;
    }
    public int showCartInterface() {
        int choice = -1;

        while (choice != 0) {
            System.out.println("Customer Cart Interface:");
            System.out.println("1. View Cart");
            System.out.println("2. Proceed to Checkout");
            System.out.println("0. Go back");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    // Reuse the same scanner for the cart menu.
                    CartMenu cartMenu = new CartMenu(customerCart, sc);
                    int cartChoice = -1;
                    while (cartChoice != 0) {
                        cartChoice = cartMenu.show();
                    }
                    break;

                case 2:
                    System.out.println("Proceeding to Checkout...");
                    PaymentCheckout.paymentMenu(customerCart, customer);
                    break;

                case 0:
                    System.out.println("Going back to the previous menu.");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

        return choice;
    }
}
