package features.promotions;

// Strategy: each discount algorithm returns the amount to pay.
public interface DiscountStrategy {
    float apply(float amount);
}
