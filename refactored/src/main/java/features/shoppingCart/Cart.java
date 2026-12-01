package features.shoppingCart;

import java.util.Scanner;

import features.productManagement.Product;
import features.userAuth.Customer;
import features.utilityClasses.Collection;

public class Cart {
    private Scanner sc = new Scanner(System.in);
    private Collection<CartProduct> cartItems = new Collection<CartProduct>();
    private float totalPrice = 0;

    public float getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(float total) {
        totalPrice = total;
    }

    public Collection<CartProduct> getCartItems() {
        return cartItems;
    }

    public void addToCart(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity to add must be greater than zero.");
        }

        CartProduct existingProduct = findProductInCart(product);
        int currentQuantity = existingProduct == null
                ? 0
                : existingProduct.getQuantityInCart();

        // Include units already in the cart.
        if ((long) currentQuantity + quantity > product.getProductQuantity()) {
            throw new IllegalArgumentException(
                    "Not enough quantity in stock.");
        }

        if (existingProduct != null) {
            existingProduct.incrementQuantityInCart(quantity);
            totalPrice += product.getProductPrice()
                    * (1 - product.getProductDiscountPercent() / 100)
                    * quantity;
        } else {
            CartProduct productToAdd = new CartProduct(product, quantity);
            cartItems.addCollectable(productToAdd);
            totalPrice += productToAdd.getTotalPrice();
        }
    }

    // Helper method to find a product in the cart
    private CartProduct findProductInCart(Product product) {
        for (CartProduct cartProduct : cartItems.getCollection()) {
            if (cartProduct.getAssosiatedProduct().equals(product)) {
                return cartProduct;
            }
        }
        return null; // Product not found in the cart
    }

    public int cartMenu() {
        System.out.println("You have " + cartItems.getCollection().size() + " total Items");
        System.out.println("Your total comes up to $" + totalPrice);
        System.out.println("&|-----------------------------------|&");
        cartItems.listCollection();
        System.out.println("&|-----------------------------------|&");

        System.out.println("Choose an action:");
        System.out.println("1. Add quantity");
        System.out.println("2. Lower quantity");
        System.out.println("3. Remove product");
        System.out.println("0. Exit");

        int choice = sc.nextInt();
        sc.nextLine(); // consume the newline character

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
        return choice;
    }

    private void addQuantity() {
        System.out.println("Enter the product number (first product is 1):");
        int index = sc.nextInt(); sc.nextLine();
        if (index < 1 || index > cartItems.getCollection().size()) {
            System.out.println("Invalid index. No product found."); return;
        }
        CartProduct item = cartItems.getCollection().get(index - 1);
        System.out.println("Enter the quantity to add:");
        int quantity = sc.nextInt(); sc.nextLine();
        try {
            addToCart(item.getAssosiatedProduct(), quantity);
            System.out.println("Quantity added successfully!");
        } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
    }

    private void lowerQuantity() {
        System.out.println("Enter the product number (first product is 1):");
        int index = sc.nextInt(); sc.nextLine();
        if (index < 1 || index > cartItems.getCollection().size()) {
            System.out.println("Invalid index. No product found."); return;
        }
        CartProduct item = cartItems.getCollection().get(index - 1);
        System.out.println("Enter the quantity to lower:");
        int quantity = sc.nextInt(); sc.nextLine();
        try {
            item.decrementQuantityInCart(quantity, cartItems);
            totalPrice -= item.getAssosiatedProduct().getProductPrice()
                    * (1 - item.getAssosiatedProduct().getProductDiscountPercent() / 100) * quantity;
            if (cartItems.getCollection().isEmpty()) totalPrice = 0;
            System.out.println("Quantity lowered successfully!");
        } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
    }

    private void removeProduct() {
        System.out.println("Enter the product number (first product is 1):");
        int index = sc.nextInt(); sc.nextLine();
        if (index < 1 || index > cartItems.getCollection().size()) {
            System.out.println("Invalid index. No product found."); return;
        }
        CartProduct item = cartItems.getCollection().get(index - 1);
        totalPrice -= item.getTotalPrice(); item.removeCartProduct(cartItems);
        if (cartItems.getCollection().isEmpty()) totalPrice = 0;
        System.out.println("Product removed successfully!");
    }

    public void clearCart() {
        cartItems.getCollection().clear();
        totalPrice = 0;
    }

}
