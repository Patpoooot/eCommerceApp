package features.orderProcessing;

import features.payment.PaymentGateway;
import features.productManagement.Product;
import features.shoppingCart.Cart;
import features.shoppingCart.CartProduct;
import features.trasnactionHistory.Order;
import features.userAuth.Customer;
import features.utilityClasses.Collection;

public class CheckoutService {
    public enum Status {
        SUCCESS,
        EMPTY_CART,
        PRODUCT_REMOVED,
        INSUFFICIENT_STOCK,
        PAYMENT_DECLINED
    }

    public record Result(Status status, String unavailableProductLabel) {
    }

    private final PaymentGateway gateway;

    private final Collection<Product> catalogue;

    public CheckoutService(PaymentGateway gateway, Collection<Product> catalogue) {
        this.gateway = gateway;
        this.catalogue = catalogue;
    }

    public Result checkout(Cart cart, Customer customer) {
        if (cart.entryCount() == 0) {
            return new Result(Status.EMPTY_CART, null);
        }

        // Check every item before requesting payment or changing stock.
        for (CartProduct item : cart.items()) {
            Product product = item.getAssociatedProduct();
            if (catalogue.findFirst(candidate ->
                    candidate.getProductID() == product.getProductID()).isEmpty()) {
                return new Result(Status.PRODUCT_REMOVED, product.getProductLabel());
            }
            if (item.getQuantityInCart() > product.getProductQuantity()) {
                return new Result(Status.INSUFFICIENT_STOCK, product.getProductLabel());
            }
        }

        float totalToPay = cart.getTotalPrice();
        if (totalToPay != 0f && !gateway.pay(totalToPay)) {
            return new Result(Status.PAYMENT_DECLINED, null);
        }

        Order order = new Order(cart.items(), totalToPay, customer.getUserName());
        for (CartProduct item : cart.items()) {
            Product product = item.getAssociatedProduct();
            product.setProductQuantity(product.getProductQuantity() - item.getQuantityInCart());
        }

        customer.getCustomerTransactionHistory().addCollectable(order);
        cart.clearCart();
        return new Result(Status.SUCCESS, null);
    }
}
