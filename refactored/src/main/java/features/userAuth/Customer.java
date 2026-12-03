package features.userAuth;

import features.console.menu.CustomerMenu;
import java.util.Scanner;
import features.console.product.ProductCategoryRegistry;

import java.util.Random;
import features.orderProcessing.PaymentCheckout;
import features.productManagement.Product;
import features.promotions.Discount;
import features.promotions.PercentageDiscount;
import features.search.FilteredProducts;
import features.search.SearchProduct;
import features.shoppingCart.Cart;
import features.console.menu.CartMenu;
import features.shoppingCart.CartProduct;
import features.trasnactionHistory.Order;
import features.userRating.Rating;
import features.utilityClasses.Collection;

// Console screens still here receive App's scanner as a parameter; task A4 moves them to CustomerMenu.
public class Customer extends User {

    private final Cart customerCart;
    private final Collection<Order> customerTransactionHistory;

    public Collection<Order> getCustomerTransactionHistory() {
        return customerTransactionHistory;
    }

    // Offers the discount to the cart and returns the message; the menu prints it.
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

    public void viewTransactionHistory(Scanner sc) {
        System.out.println("Transaction History:");

        for (Order order : customerTransactionHistory.getCollection()) {
            System.out.println(order);
            System.out.println("-----------------------------");

            // Ask the user if they want to leave a rating for each product in the order
            for (CartProduct cartProduct : order.getOrder().getCollection()) {
                Product purchasedProduct = cartProduct.getAssosiatedProduct();
                System.out.println(
                        "Do you want to leave a rating for " + purchasedProduct.getProductLabel() + "? (yes/no)");
                String leaveRatingChoice = sc.nextLine();

                if (leaveRatingChoice.equalsIgnoreCase("yes")) {
                    System.out.println("Enter your rating (1-4):");
                    int ratingValue = sc.nextInt();
                    sc.nextLine(); // Consume the newline character

                    // Validate the rating value (assuming it should be between 1 and 4)
                    if (ratingValue >= 1 && ratingValue <= 4) {
                        System.out.println("Enter your feedback:");
                        String feedback = sc.nextLine();
                        // Create a new Rating object and add it to the product's ratings
                        Rating newRating = new Rating(ratingValue, feedback, this);
                        purchasedProduct.getCustomerRatings().addCollectable(newRating);
                        purchasedProduct.calculateAverageOfStars();
                        System.out.println("Thank you for your rating!");
                    } else {
                        System.out.println("Invalid rating value. Rating should be between 1 and 4.");
                    }
                }
            }
        }
    }

    public Customer(String userName, String userPassword, int userAccessLevel) {
        super(userName, userPassword, userAccessLevel);
        customerCart = new Cart();
        customerTransactionHistory = new Collection<Order>();
    }

    // Customer menu

    public int viewProductRatingsInterface(Collection<Product> products, Scanner sc) {
        while (true) {
            System.out.println("Enter the number of the product you want to view ratings for enter -1 to exit:");
            int productNumber = sc.nextInt();
            sc.nextLine(); // Consume the newline character

            if (productNumber > 0 && productNumber <= products.getCollection().size()) {
                Product selectedProduct = products.getCollection().get(productNumber - 1);
                selectedProduct.getCustomerRatings().listCollection();
            } else if (productNumber == -1)
                return 0;
        }

    }

    public int viewProductRatingsInterface(Product product, Scanner sc) {
        while (true) {
            System.out.println("Enter the number of the product you want to view ratings for enter -1 to exit:");
            int productNumber = sc.nextInt();
            sc.nextLine(); // Consume the newline character

            if (productNumber == 1) {
                product.getCustomerRatings().listCollection();
            } else if (productNumber == -1)
                return 0;
        }

    }

    public int customerIsLoggedInWelcome(int userIndex, Scanner sc) {
        //welcome page for customer to access other pages or to log out 
        //in the diagrma provided in github every page goes back to the welcome page 
        // for simplicity reasons i didn't implement a more complex approach where pages are linked together , instead most of the menus are linked together throught the welcome page
        // althought this affects User experience , it's okey haha
        System.out.println("Welcome back Customer " + this.getUserName() + " " + this.getUserID());
        boolean isValidChoice = false;
        int choice = -1;
        while (!isValidChoice) {

            System.out.println("1) Shopping page");
            System.out.println("2)Your cart");
            System.out.println("3) Account settings");
            System.out.println("4) Log out");
            System.out.println("5) View transaction history");
            System.out.println("6) apply a discount");
            choice = sc.nextInt();
            sc.nextLine();
            if (!(choice != 1 && choice != 2 && choice != 3 && choice != 4 && choice != 5))
                isValidChoice = true;
            if (choice == 6) {
                System.out.println("Generating a discount value");
                float discountPercentage = Discount.tryingToGetDiscount();
                System.out.println(applyDiscount(discountPercentage));
                System.out.println("Updated Cart Total: $" + customerCart.getTotalPrice());
                isValidChoice = true;
            }
        }
        return choice;
    }

    public int customerShoppingPage(int userIndex, Collection<Product> products,
            ProductCategoryRegistry categories, Scanner sc) {
        CustomerMenu menu = new CustomerMenu(this, customerCart, sc);
        return menu.showShoppingPage(products, categories);
    }

    public int customerCartInterface(int userIndex, Scanner sc) {
        CustomerMenu menu = new CustomerMenu(this, customerCart, sc);
        return menu.showCartInterface();
    }

    public int customerPaymentInterface(int userIndex) {
        //todo 
        return 0;
    }

    public int customerAccountSettingsInterface(int userIndex, Scanner sc) {
        CustomerMenu menu = new CustomerMenu(this, customerCart, sc);
        menu.showAccountSettings();
        return 0;
    }

    public boolean customerNavigation(int userIndex, Collection<Product> products,
            ProductCategoryRegistry categories, Scanner sc) {
        boolean logout = false;
        boolean shouldGoBack = false;

        while (!logout) {
            int loggedInWelcomeResult = customerIsLoggedInWelcome(userIndex, sc);
            int customerShoppingPageResult = -1;
            int customerCartInterfaceResult = -1;
            int customerPaymentInterfaceResult = -1;
            int customerAccountSettingsResult = -1;

            switch (loggedInWelcomeResult) {
                case 4:
                    // The user chose to log out
                    logout = true;
                    break;
                case 1:

                    customerShoppingPageResult = customerShoppingPage(userIndex, products, categories, sc);

                    break;
                case 2:
                    customerCartInterfaceResult = customerCartInterface(userIndex, sc);
                    break;
                case 3:
                    customerAccountSettingsResult = customerAccountSettingsInterface(userIndex, sc);
                    break;
                case 5:
                    viewTransactionHistory(sc);
                    break;
                default:
                    break;
            }

            switch (customerShoppingPageResult) {
                case 4:
                    // Go back to the customer welcome page
                    shouldGoBack = true;
                    break;
                default:
                    break;
            }

            switch (customerCartInterfaceResult) {
                case 0:
                    // Go back to the customer welcome page
                    shouldGoBack = true;
                    break;
                default:
                    break;
            }

            switch (customerPaymentInterfaceResult) {
                // Implement cases for payment interface as needed
                default:
                    break;
            }

            // Add more switch statements or conditions for other sections as needed.

            // Break out of the loop if shouldGoBack is true

        }
        return logout;
    }

}
