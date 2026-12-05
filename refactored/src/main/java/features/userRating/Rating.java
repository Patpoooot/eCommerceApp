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

    public String ratingMention() {
        String description = switch (numberOfStars) {
            case 1 -> "very insatisfied";
            case 2 -> "insatisfied";
            case 3 -> "satisfied";
            case 4 -> "very satisfied";
            default -> throw new IllegalStateException("Invalid rating: " + numberOfStars);
        };
        return numberOfStars + " star(s) (" + description + ")";
    }

    @Override
    public String toString() {
        return String.join(System.lineSeparator(),
                "&_______________________________&",
                associatedCustomer.getUserName(),
                ratingMention(),
                "-----------------------",
                userFeedback,
                "-----------------------");
    }
}
