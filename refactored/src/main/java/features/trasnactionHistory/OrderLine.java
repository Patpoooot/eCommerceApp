package features.trasnactionHistory;

// Copied values, not a product reference: later catalogue edits must not rewrite a past order.
public final class OrderLine {
    private final int productId;
    private final String label;
    private final float unitPrice;
    private final int quantity;

    public OrderLine(int productId, String label, float unitPrice, int quantity) {
        this.productId = productId;
        this.label = label;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public int getProductId() {
        return productId;
    }

    public String getLabel() {
        return label;
    }

    public float getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public float getLineTotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        return label + " x" + quantity + " at $" + unitPrice + " = $" + getLineTotal();
    }
}
