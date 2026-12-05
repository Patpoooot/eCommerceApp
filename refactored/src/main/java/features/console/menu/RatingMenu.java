package features.console.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import features.console.ConsoleBox;
import features.productManagement.Product;
import features.userAuth.Customer;
import features.userRating.Rating;
import features.utilityClasses.Collection;

final class RatingMenu {
    private final Customer customer;
    private final Scanner sc;

    RatingMenu(Customer customer, Scanner sc) {
        this.customer = customer;
        this.sc = sc;
    }

    private void showRatingsOf(Product product) {
        List<String> rows = new ArrayList<>();
        for (Rating rating : product.getCustomerRatings().getCollection()) {
            if (!rows.isEmpty()) {
                rows.add("");
            }
            rows.add(String.format("%-15s %s", rating.getAuthorName(), rating.starsText()));
            rows.add(rating.getUserFeedback());
        }
        if (rows.isEmpty()) {
            rows.add("No ratings yet.");
        }
        ConsoleBox.print("Ratings for " + product.getProductLabel(), rows);
    }

    void askForRating(Product purchasedProduct) {
        System.out.println(
                "Do you want to leave a rating for " + purchasedProduct.getProductLabel() + "? (yes/no)");
        if (!sc.nextLine().equalsIgnoreCase("yes")) {
            return;
        }

        System.out.println("Enter your rating (1-4):");
        int stars = sc.nextInt();
        sc.nextLine();
        // Checked before asking for feedback, so an invalid rating ends the dialog early.
        if (!Rating.isValidStars(stars)) {
            System.out.println("Invalid rating value. Rating should be between 1 and 4.");
            return;
        }

        System.out.println("Enter your feedback:");
        customer.rate(purchasedProduct, stars, sc.nextLine());
        System.out.println("Thank you for your rating!");
    }

    void showProductRatings(Collection<Product> products) {
        while (true) {
            System.out.println("Enter a product number to see its ratings, or -1 to go back:");
            int productNumber = sc.nextInt();
            sc.nextLine();

            if (productNumber > 0 && productNumber <= products.getCollection().size()) {
                showRatingsOf(products.getCollection().get(productNumber - 1));
            } else if (productNumber == -1) {
                return;
            }
        }
    }
}
