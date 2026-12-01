package features.shoppingCart;

import features.productManagement.Product;
import features.utilityClasses.Collection;

public class CartProduct {
    private Product assosiatedProduct;
    private int quantityInCart;
    private float totalPrice;

    //Constructor
    public CartProduct(Product assosiatedProduct, int quantityInCart) {
        // Keep zero allowed, as expected by the existing constructor test.
        if (quantityInCart < 0) {
            throw new IllegalArgumentException(
                    "Quantity in cart cannot be negative.");
        }

        this.assosiatedProduct = assosiatedProduct;
        this.quantityInCart = quantityInCart;
        this.totalPrice = assosiatedProduct.getProductPrice()
                * (1 - assosiatedProduct.getProductDiscountPercent() / 100)
                * quantityInCart;
    }

    //getters
    public float getTotalPrice() {
        return totalPrice;
    }

    public int getQuantityInCart() {
        return quantityInCart;
    }

    public Product getAssosiatedProduct() {
        return assosiatedProduct;
    }

    //Cart management methods (will be used in the Cart menu)
    public void incrementQuantityInCart(int quantity) {
        // Validate before changing anything.
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity to add must be greater than zero.");
        }

        quantityInCart += quantity;
        totalPrice += assosiatedProduct.getProductPrice()
                * (1 - assosiatedProduct.getProductDiscountPercent() / 100)
                * quantity;
    }

    public void decrementQuantityInCart(int quantity, Collection<CartProduct> cartProducts) {
        // Reject invalid removals before changing quantity or price.
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity to remove must be greater than zero.");
        }

        if (quantity > quantityInCart) {
            throw new IllegalArgumentException(
                    "Cannot remove more units than the cart contains.");
        }

        quantityInCart -= quantity;
        totalPrice -= assosiatedProduct.getProductPrice() * (1 - assosiatedProduct.getProductDiscountPercent() / 100)
                * quantity;
        //Handle scenario where quantity = 0
        if (quantityInCart == 0) {
            totalPrice = 0;
            removeCartProduct(cartProducts);
        }
    }

    public void removeCartProduct(Collection<CartProduct> cartProducts) {
        cartProducts.removeCollectable(this);
    }

    public String toString() {
        System.out.println("Product's name: " + assosiatedProduct.productCategory());
        System.out.println("Product's name: " + assosiatedProduct.getProductLabel());
        System.out.println("Price per unit: " + assosiatedProduct.getProductPrice());
        System.out.println("Quantity in cart: " + quantityInCart);
        System.out.println("Total price: " + totalPrice);
        return "";
    }

    

}
