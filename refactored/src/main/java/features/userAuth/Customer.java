package features.userAuth;

import features.productManagement.Product;
import features.promotions.PercentageDiscount;
import features.shoppingCart.Cart;
import features.trasnactionHistory.Order;
import features.userRating.Rating;
import features.utilityClasses.Collection;

public class Customer extends User {

    private final Cart customerCart;
    private final Collection<Order> customerTransactionHistory;

    public Customer(String userName, String userPassword, int userAccessLevel) {
        super(userName, userPassword, userAccessLevel);
        customerCart = new Cart();
        customerTransactionHistory = new Collection<Order>();
    }

    public Cart getCart() {
        return customerCart;
    }

    public Collection<Order> getCustomerTransactionHistory() {
        return customerTransactionHistory;
    }

    public String applyDiscount(float discountFactor) {
        if (discountFactor == 0) {
            return "No discount this time.";
        }
        // Whole percent: 0.15f * 100 would print as 15.000001.
        int percent = Math.round(discountFactor * 100);
        if (customerCart.offerDiscount(new PercentageDiscount(discountFactor))) {
            return "Discount of " + percent + "% applied successfully!";
        }
        return "Discount of " + percent
                + "% is not better than your current discount. Keeping the current one.";
    }

    public void rate(Product product, int stars, String feedback) {
        product.getCustomerRatings().addCollectable(new Rating(stars, feedback, this));
        product.calculateAverageOfStars();
    }
}
