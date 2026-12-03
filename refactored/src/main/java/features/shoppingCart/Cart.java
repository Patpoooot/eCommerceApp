package features.shoppingCart;

import java.util.List;

import features.productManagement.Product;
import features.promotions.DiscountStrategy;
import features.promotions.NoDiscount;
import features.utilityClasses.Collection;

// Context of the Strategy pattern: the discount algorithm is delegated to a DiscountStrategy.
public class Cart {
    // Used only to compare two discount strategies on the same amount.
    private static final float COMPARISON_AMOUNT = 100f;

    private final Collection<CartProduct> cartItems = new Collection<>();
    private DiscountStrategy discountStrategy = new NoDiscount();

    // Sum of the item totals, before the cart discount.
    public float getSubtotal() {
        float subtotal = 0;
        for (CartProduct item : cartItems.getCollection()) {
            subtotal += item.getTotalPrice();
        }
        return subtotal;
    }

    // Amount to pay: calculated each time, so it always matches the items.
    public float getTotalPrice() {
        return discountStrategy.apply(getSubtotal());
    }

    public void setDiscountStrategy(DiscountStrategy discountStrategy) {
        this.discountStrategy = discountStrategy;
    }

    // Keeps the better discount: the offer is used only if it charges less.
    public boolean offerDiscount(DiscountStrategy offered) {
        if (offered.apply(COMPARISON_AMOUNT) < discountStrategy.apply(COMPARISON_AMOUNT)) {
            discountStrategy = offered;
            return true;
        }
        return false;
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
        validateAddition(product, quantity);

        CartProduct existingProduct = findProductInCart(product);
        if (existingProduct != null) {
            existingProduct.incrementQuantityInCart(quantity);
        } else {
            cartItems.addCollectable(new CartProduct(product, quantity));
        }
    }

    // The single place for the addition rules, so a menu can check before asking to confirm.
    public void validateAddition(Product product, int quantity) {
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
    }

    public void removeProduct(int productId) {
        CartProduct item = findByProductId(productId);
        item.removeCartProduct(cartItems);
    }

    private CartProduct findByProductId(int productId) {
        for (CartProduct item : cartItems.getCollection()) {
            if (item.getAssosiatedProduct().getProductID() == productId) {
                return item;
            }
        }
        throw new IllegalArgumentException("Product not found in cart.");
    }

    // After a purchase the next cart starts without a discount.
    public void clearCart() {
        cartItems.getCollection().clear();
        discountStrategy = new NoDiscount();
    }

}
