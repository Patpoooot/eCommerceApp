package features.orderProcessing;

import features.payment.PaymentGateway;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import features.trasnactionHistory.Order;
import features.userAuth.Customer;

public class CheckoutService {
    public enum Status {
        SUCCESS,
        EMPTY_CART,
        INSUFFICIENT_STOCK,
        PAYMENT_DECLINED
    }

    public record Result(Status status, String unavailableProductLabel) {
    }

    private final PaymentGateway gateway;

    public CheckoutService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public Result checkout(Cart cart, Customer customer) {
        // Nothing to buy: stop before asking for card details.
        if (cart.entryCount() == 0) {
            return new Result(Status.EMPTY_CART, null);
        }

        // Check every item before requesting payment or changing stock.
        for (CartProduct item : cart.items()) {
            Product product = item.getAssosiatedProduct();
            if (item.getQuantityInCart() > product.getProductQuantity()) {
                return new Result(Status.INSUFFICIENT_STOCK, product.getProductLabel());
            }
        }

        float totalToPay = cart.getTotalPrice();
        if (!gateway.pay(totalToPay)) {
            return new Result(Status.PAYMENT_DECLINED, null);
        }

        Order order = new Order(cart.getCartItems(), totalToPay, customer.getUserName());
        for (CartProduct item : cart.items()) {
            Product product = item.getAssosiatedProduct();
            product.setProductQuantity(product.getProductQuantity() - item.getQuantityInCart());
        }

        customer.getCustomerTransactionHistory().addCollectable(order);
        cart.clearCart();
        return new Result(Status.SUCCESS, null);
    }
}
