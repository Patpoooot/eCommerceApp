package features.console.menu;

import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import java.util.Scanner;

public class CartMenu {
    private final Cart cart;
    private final Scanner sc;

    public CartMenu(Cart cart, Scanner sc) {
        this.cart = cart;
        this.sc = sc;
    }

    public int show() {
        System.out.println("You have " + cart.entryCount() + " total Items");
        System.out.println("Your total comes up to $" + cart.getTotalPrice());
        System.out.println("&|-----------------------------------|&");

        for (CartProduct item : cart.items()) {
            // Preserve the existing item display during this extraction.
            item.toString();
            System.out.println("-----------------------------");
        }

        System.out.println("&|-----------------------------------|&");
        System.out.println("Choose an action:");
        System.out.println("1. Add quantity");
        System.out.println("2. Lower quantity");
        System.out.println("3. Remove product");
        System.out.println("0. Exit");

        int choice = sc.nextInt();
        sc.nextLine();

        try {
            switch (choice) {
                case 1:
                    addQuantity();
                    break;
                case 2:
                    lowerQuantity();
                    break;
                case 3:
                    removeProduct();
                    break;
                case 0:
                    System.out.println("Exiting cart menu.");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } catch (IllegalArgumentException e) {
            // Display business validation failures without leaving the menu.
            System.out.println(e.getMessage());
        }

        return choice;
    }

    private int readProductId() {
        System.out.println("Enter the product number (first product is 1):");
        int number = sc.nextInt();
        sc.nextLine();

        // Convert the displayed number into the actual product ID.
        return cart.productIdAt(number - 1);
    }

    private void addQuantity() {
        int productId = readProductId();

        System.out.println("Enter the quantity to add:");
        int quantity = sc.nextInt();
        sc.nextLine();

        cart.increaseQuantity(productId, quantity);
        System.out.println("Quantity added successfully!");
    }

    private void lowerQuantity() {
        int productId = readProductId();

        System.out.println("Enter the quantity to lower:");
        int quantity = sc.nextInt();
        sc.nextLine();

        cart.decreaseQuantity(productId, quantity);
        System.out.println("Quantity lowered successfully!");
    }

    private void removeProduct() {
        int productId = readProductId();

        cart.removeProduct(productId);
        System.out.println("Product removed successfully!");
    }
}
