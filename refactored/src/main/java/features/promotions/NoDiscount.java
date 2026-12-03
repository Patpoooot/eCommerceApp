package features.promotions;

public class NoDiscount implements DiscountStrategy {
    public float apply(float amount) {
        return amount;
    }
}
