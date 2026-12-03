package features.promotions;

// Concrete strategy: removes a fixed share of the amount (0.15 means 15% off).
public class PercentageDiscount implements DiscountStrategy {
    private final float rate;

    public PercentageDiscount(float rate) {
        if (rate < 0 || rate > 1) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 1.");
        }
        this.rate = rate;
    }

    public float apply(float amount) {
        return amount * (1 - rate);
    }
}
