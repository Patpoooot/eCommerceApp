package features.shoppingCart;

import java.util.List;

import features.productManagement.Product;
import features.utilityClasses.Collection;

public class Cart {
    private final Collection<CartProduct> cartItems = new Collection<>();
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

    public int entryCount() {
        return cartItems.getCollection().size();
    }

    // The menu can read entries without modifying the list structure.
    public List<CartProduct> items() {
        return List.copyOf(cartItems.getCollection());
    }

    public int productIdAt(int index) {
        if (index < 0 || index >= entryCount()) {
            throw new IllegalArgumentException("Invalid index. No product found.");
        }
        return cartItems.getCollection().get(index)
                .getAssosiatedProduct().getProductID();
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

    public void increaseQuantity(int productId, int quantity) {
        CartProduct item = findByProductId(productId);
        // Reuse quantity and stock validation.
        addToCart(item.getAssosiatedProduct(), quantity);
    }

    public void decreaseQuantity(int productId, int quantity) {
        CartProduct item = findByProductId(productId);
        // CartProduct validates before changing its state.
        item.decrementQuantityInCart(quantity, cartItems);
        totalPrice -= item.getAssosiatedProduct().getProductPrice()
                * (1 - item.getAssosiatedProduct().getProductDiscountPercent() / 100)
                * quantity;
        if (entryCount() == 0) {
            totalPrice = 0;
        }
    }

    public void removeProduct(int productId) {
        CartProduct item = findByProductId(productId);
        totalPrice -= item.getTotalPrice();
        item.removeCartProduct(cartItems);
        if (entryCount() == 0) {
            totalPrice = 0;
        }
    }

    private CartProduct findByProductId(int productId) {
        for (CartProduct item : cartItems.getCollection()) {
            if (item.getAssosiatedProduct().getProductID() == productId) {
                return item;
            }
        }
        throw new IllegalArgumentException("Product not found in cart.");
    }

    public void clearCart() {
        cartItems.getCollection().clear();
        totalPrice = 0;
    }

}
