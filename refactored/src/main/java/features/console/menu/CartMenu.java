package features.console.menu;

import features.console.ConsoleBox;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CartMenu {
    private final Cart cart;
    private final Scanner sc;

    public CartMenu(Cart cart, Scanner sc) {
        this.cart = cart;
        this.sc = sc;
    }

    // Numbered because the actions below select an item by its number.
    private List<String> cartRows() {
        List<String> rows = new ArrayList<>();
        int number = 1;
        for (CartProduct item : cart.items()) {
            rows.add(String.format("%2d. %-11.11s x%-3d %10s = %10s", number,
                    item.getAssociatedProduct().getProductLabel(), item.getQuantityInCart(),
                    ConsoleBox.money(item.getUnitPrice()), ConsoleBox.money(item.getTotalPrice())));
            number++;
        }
        if (rows.isEmpty()) {
            rows.add("Your cart is empty.");
            return rows;
        }
        rows.add("");
        if (cart.getTotalPrice() < cart.getSubtotal()) {
            rows.add(String.format("%-34s%10s", "Subtotal:", ConsoleBox.money(cart.getSubtotal())));
            rows.add(String.format("%-34s%10s", "Total after discount:", ConsoleBox.money(cart.getTotalPrice())));
        } else {
            rows.add(String.format("%-34s%10s", "Total:", ConsoleBox.money(cart.getTotalPrice())));
        }
        return rows;
    }

    public int show() {
        System.out.println();
        ConsoleBox.print("Your cart", cartRows());
        System.out.println("Choose an action:");
        System.out.println("1) Add quantity");
        System.out.println("2) Lower quantity");
        System.out.println("3) Remove product");
        System.out.println("0) Exit");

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
            System.out.println(e.getMessage());
        }

        return choice;
    }

    private int readProductId() {
        System.out.println("Enter the product number (first product is 1):");
        int number = sc.nextInt();
        sc.nextLine();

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
