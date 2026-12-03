package features.promotions;

// Concrete strategy: the customer pays the full amount.
public class NoDiscount implements DiscountStrategy {
    public float apply(float amount) {
        return amount;
    }
}
