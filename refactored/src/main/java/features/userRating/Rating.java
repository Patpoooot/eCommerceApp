package features.userRating;

import features.userAuth.Customer;

public class Rating {
    private int numberOfStars;
    private String userFeedback;
    private final Customer associatedCustomer;

    public static boolean isValidStars(int numberOfStars) {
        return numberOfStars >= 1 && numberOfStars <= 4;
    }

    public Rating(int numberOfStars, String userFeedback, Customer associatedCustomer) {
        if (!isValidStars(numberOfStars)) {
            throw new IllegalArgumentException("Rating should be between 1 and 4.");
        }
        this.numberOfStars = numberOfStars;
        this.userFeedback = userFeedback;
        this.associatedCustomer = associatedCustomer;
    }

    public int getNumberOfStars() {
        return numberOfStars;
    }

    public String getUserFeedback() {
        return userFeedback;
    }

    public String getAuthorName() {
        return associatedCustomer.getUserName();
    }

    public String starsText() {
        switch (numberOfStars) {
            case 1:
                return "1 star (very dissatisfied)";
            case 2:
                return "2 stars (dissatisfied)";
            case 3:
                return "3 stars (satisfied)";
            default:
                return "4 stars (very satisfied)";
        }
    }

    @Override
    public String toString() {
        return getAuthorName() + ": " + starsText() + ", " + userFeedback;
    }
}
