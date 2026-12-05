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

    public void ratingMention() {
        switch (numberOfStars) {
            case 1:
                System.out.println(numberOfStars + " star(s) (very insatisfied)");
                break;
            case 2:
                System.out.println(numberOfStars + " star(s) (insatisfied)");
                break;
            case 3:
                System.out.println(numberOfStars + " star(s) (satisfied)");
                break;
            case 4:
                System.out.println(numberOfStars + " star(s) (very satisfied)");
            default:
                break;
        }
    }

    public String toString() {
        System.out.println("&_______________________________&");
        System.out.println(associatedCustomer.getUserName());
        ratingMention();
        System.out.println("-----------------------");
        System.out.println(userFeedback);
        System.out.println("-----------------------");

        return "";
    }
}
