package features.shoppingCart;

import features.productManagement.Product;
import features.utilityClasses.Collection;

public class CartProduct {
    private Product associatedProduct;
    private int quantityInCart;
    // Captured when the item enters the cart: later catalogue price changes don't apply.
    private final float unitPrice;

    public CartProduct(Product associatedProduct, int quantityInCart) {
        if (quantityInCart < 0) {
            throw new IllegalArgumentException(
                    "Quantity in cart cannot be negative.");
        }

        this.associatedProduct = associatedProduct;
        this.quantityInCart = quantityInCart;
        this.unitPrice = associatedProduct.getProductPrice()
                * (1 - associatedProduct.getProductDiscountPercent() / 100);
    }

    public float getTotalPrice() {
        return unitPrice * quantityInCart;
    }

    public float getUnitPrice() {
        return unitPrice;
    }

    public int getQuantityInCart() {
        return quantityInCart;
    }

    public Product getAssociatedProduct() {
        return associatedProduct;
    }

    public void incrementQuantityInCart(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity to add must be greater than zero.");
        }

        quantityInCart += quantity;
    }

    public void decrementQuantityInCart(int quantity, Collection<CartProduct> cartProducts) {
        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity to remove must be greater than zero.");
        }

        if (quantity > quantityInCart) {
            throw new IllegalArgumentException(
                    "Cannot remove more units than the cart contains.");
        }

        quantityInCart -= quantity;
        if (quantityInCart == 0) {
            removeCartProduct(cartProducts);
        }
    }

    public void removeCartProduct(Collection<CartProduct> cartProducts) {
        cartProducts.removeCollectable(this);
    }

    @Override
    public String toString() {
        return String.join(System.lineSeparator(),
                "Category: " + associatedProduct.categoryName(),
                "Product's name: " + associatedProduct.getProductLabel(),
                "Price per unit: " + associatedProduct.getProductPrice(),
                "Quantity in cart: " + quantityInCart,
                "Total price: " + getTotalPrice());
    }

    

}
