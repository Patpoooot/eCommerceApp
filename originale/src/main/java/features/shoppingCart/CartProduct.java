package features.shoppingCart;

import features.productManagement.Product;
import features.utilityClasses.Collection;

public class CartProduct {
    private Product assosiatedProduct;
    private int quantityInCart;
    private float totalPrice;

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
        quantityInCart += quantity;
        totalPrice += assosiatedProduct.getProductPrice() * (1 - assosiatedProduct.getProductDiscountPercent() / 100);
        // Quantity increases correctly, but the total price increases by only one unit’s price
    }

    public void decrementQuantityInCart(int quantity, Collection<CartProduct> cartProducts) {
        quantityInCart -= quantity;
        totalPrice -= assosiatedProduct.getProductPrice() 
                * (1 - assosiatedProduct.getProductDiscountPercent() / 100)
                * quantityInCart;
        //Handle scenario where quantity = 0
        if (quantityInCart == 0)
            removeCartProduct(cartProducts);

        /*
        Suppose the cart contains 4 items, and the user remove 1:
        - quantity is 1: the number being removed.
        - After the first line, quantityInCart is 3: the number remaining.
        - The second line subtracts the price of 3 items, although the user removed only 1. 
        */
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

    //Constructor
    public CartProduct(Product assosiatedProduct, int quantityInCart) {
        this.assosiatedProduct = assosiatedProduct;
        this.quantityInCart = quantityInCart;
        this.totalPrice = assosiatedProduct.getProductPrice()
                * (1 - assosiatedProduct.getProductDiscountPercent() / 100)
                * quantityInCart;
    }

}
