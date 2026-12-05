package features.trasnactionHistory;

import java.util.ArrayList;
import java.util.List;

import features.productManagement.Product;
import features.shoppingCart.CartProduct;

public class Order {
    private static int orderCounter = 0;
    private final int orderID;
    private final String orderUsername;
    private final float orderAmount; // what was charged, after any cart discount
    private final List<OrderLine> lines;

    public Order(List<CartProduct> cartContent, float totalPrice, String userName) {
        Order.orderCounter++;
        orderID = orderCounter;
        orderAmount = totalPrice;
        orderUsername = userName;

        List<OrderLine> copiedLines = new ArrayList<>();
        for (CartProduct item : cartContent) {
            Product product = item.getAssociatedProduct();
            copiedLines.add(new OrderLine(product.getProductID(), product.getProductLabel(),
                    item.getUnitPrice(), item.getQuantityInCart()));
        }
        lines = List.copyOf(copiedLines);
    }

    public List<OrderLine> getLines() {
        return lines;
    }

    public int getOrderID() {
        return orderID;
    }

    public String getOrderUsername() {
        return orderUsername;
    }

    public float getOrderAmount() {
        return orderAmount;
    }

    @Override
    public String toString() {
        StringBuilder orderDetails = new StringBuilder();
        orderDetails.append("Order ID: ").append(orderID).append("\n");
        orderDetails.append("Username: ").append(orderUsername).append("\n");
        orderDetails.append("Order Amount: $").append(orderAmount).append("\n");
        orderDetails.append("Order Items:\n");

        for (OrderLine line : lines) {
            orderDetails.append("  ").append(line).append("\n");
        }

        return orderDetails.toString();
    }
}
