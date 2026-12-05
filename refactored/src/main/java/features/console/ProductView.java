package features.console;

import features.productManagement.Product;
import features.utilityClasses.Collection;

public class ProductView {

    // Customers choose a product by its position in this list.
    public static void printNumbered(Collection<Product> products) {
        int number = 1;
        for (Product product : products.getCollection()) {
            ConsoleBox.print(number + ". " + product.getProductLabel(), product.details());
            number++;
        }
        printIfEmpty(products);
    }

    // Admins remove and modify a product by its ID.
    public static void printWithIds(Collection<Product> products) {
        for (Product product : products.getCollection()) {
            ConsoleBox.print("ID " + product.getProductID() + ": " + product.getProductLabel(), product.details());
        }
        printIfEmpty(products);
    }

    private static void printIfEmpty(Collection<Product> products) {
        if (products.getCollection().isEmpty()) {
            System.out.println("No products to show.");
        }
    }
}
