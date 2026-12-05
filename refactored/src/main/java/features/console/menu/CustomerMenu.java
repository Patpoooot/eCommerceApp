package features.console.menu;

import features.console.ConsoleBox;
import features.userAuth.Auth;
import features.userAuth.Customer;
import features.userAuth.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.utilityClasses.Collection;
import features.utilityClasses.PasswordInput;

import features.orderProcessing.PaymentCheckout;
import features.payment.Payment;
import features.promotions.Discount;
import features.shoppingCart.Cart;
import features.trasnactionHistory.Order;
import features.trasnactionHistory.OrderLine;

public class CustomerMenu {
    private final Customer customer;
    private final Cart customerCart;
    private final Scanner sc;
    private final PasswordInput passwords;
    private final RatingMenu ratings;
    private final ShoppingMenu shopping;

    public CustomerMenu(Customer customer, Cart customerCart, Scanner sc, PasswordInput passwords) {
        this.customer = customer;
        this.customerCart = customerCart;
        this.sc = sc;
        this.passwords = passwords;
        this.ratings = new RatingMenu(customer, sc);
        this.shopping = new ShoppingMenu(customerCart, sc, ratings);
    }

    public void showNavigation(Collection<User> users, Collection<Product> products,
            ProductCategoryRegistry categories) {
        int choice = showWelcome();
        while (choice != 4) {
            switch (choice) {
                case 1:
                    showShoppingPage(products, categories);
                    break;
                case 2:
                    showCartInterface(products);
                    break;
                case 3:
                    showAccountSettings(users);
                    break;
                case 5:
                    showTransactionHistory(products);
                    break;
                case 6:
                    showDiscount();
                    break;
                default:
                    break;
            }
            choice = showWelcome();
        }
    }

    private int showWelcome() {
        System.out.println();
        System.out.println("Welcome back Customer " + customer.getUserName());
        while (true) {
            System.out.println("1) Shopping page");
            System.out.println("2) Your cart");
            System.out.println("3) Account settings");
            System.out.println("4) Log out");
            System.out.println("5) View transaction history");
            System.out.println("6) Apply a discount");
            int choice = sc.nextInt();
            sc.nextLine();
            if (choice >= 1 && choice <= 6) {
                return choice;
            }
        }
    }

    private void showDiscount() {
        System.out.println();
        System.out.println("Generating a discount value...");
        System.out.println(customer.applyDiscount(Discount.tryingToGetDiscount()));
        System.out.println("Updated cart total: $" + customerCart.getTotalPrice());
    }

    public void showTransactionHistory(Collection<Product> products) {
        System.out.println();
        System.out.println("Transaction history");
        if (customer.getCustomerTransactionHistory().getCollection().isEmpty()) {
            System.out.println("You have no orders yet.");
        }

        for (Order order : customer.getCustomerTransactionHistory().getCollection()) {
            showOrder(order);

            for (OrderLine line : order.getLines()) {
                // The admin may have removed the product since the purchase.
                products.findFirst(product -> product.getProductID() == line.getProductId())
                        .ifPresentOrElse(
                                ratings::askForRating,
                                () -> System.out.println(
                                        line.getLabel() + " is no longer sold, so it cannot be rated."));
            }
        }
    }

    private void showOrder(Order order) {
        List<String> rows = new ArrayList<>();
        rows.add("Customer: " + order.getOrderUsername());
        rows.add("");
        for (OrderLine line : order.getLines()) {
            rows.add(String.format("%-14.14s x%-3d %10s = %10s", line.getLabel(), line.getQuantity(),
                    ConsoleBox.money(line.getUnitPrice()), ConsoleBox.money(line.getLineTotal())));
        }
        rows.add("");
        rows.add(String.format("%-33s%10s", "Total paid:", ConsoleBox.money(order.getOrderAmount())));
        ConsoleBox.print("Order " + order.getOrderID(), rows);
    }

    public int showCartInterface(Collection<Product> products) {
        int choice = -1;

        while (choice != 0) {
            System.out.println();
            System.out.println("Your cart");
            System.out.println("1) View cart");
            System.out.println("2) Proceed to checkout");
            System.out.println("0) Go back");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    CartMenu cartMenu = new CartMenu(customerCart, sc);
                    int cartChoice = -1;
                    while (cartChoice != 0) {
                        cartChoice = cartMenu.show();
                    }
                    break;

                case 2:
                    System.out.println("Proceeding to Checkout...");
                    PaymentCheckout.paymentMenu(customerCart, customer, sc, new Payment(sc), products);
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

    public void showAccountSettings(Collection<User> users) {
        boolean isValidChoice = false;

        while (!isValidChoice) {
            System.out.println();
            System.out.println("Account settings: choose what to change");
            System.out.println("1) Change username");
            System.out.println("2) Change password");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("Enter new username:");
                    if (!Auth.changeUsername(users, customer, sc.nextLine())) {
                        System.out.println("Username already exists. Please choose a different username.");
                    }
                    isValidChoice = true;
                    break;
                case 2:
                    System.out.println("Enter new password:");
                    customer.setUserPassword(passwords.read());
                    isValidChoice = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please choose again.");
                    break;
            }
        }
    }

    public int showShoppingPage(Collection<Product> products, ProductCategoryRegistry categories) {
        return shopping.showShoppingPage(products, categories);
    }
}
