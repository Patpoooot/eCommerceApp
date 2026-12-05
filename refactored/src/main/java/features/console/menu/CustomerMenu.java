package features.console.menu;

import features.console.ConsoleBox;
import features.console.ProductView;
import features.userAuth.Auth;
import features.userAuth.Customer;
import features.userAuth.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Map;
import java.util.TreeMap;
import features.console.product.ProductCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.search.FilteredProducts;
import features.search.SearchProduct;
import features.utilityClasses.Collection;
import features.utilityClasses.PasswordInput;

import features.orderProcessing.PaymentCheckout;
import features.payment.Payment;
import features.promotions.Discount;
import features.shoppingCart.Cart;
import features.trasnactionHistory.Order;
import features.trasnactionHistory.OrderLine;
import features.userRating.Rating;

public class CustomerMenu {
    private final Customer customer;
    private final Cart customerCart;
    private final Scanner sc;
    private final PasswordInput passwords;

    public CustomerMenu(Customer customer, Cart customerCart, Scanner sc, PasswordInput passwords) {
        this.customer = customer;
        this.customerCart = customerCart;
        this.sc = sc;
        this.passwords = passwords;
    }

    public void showNavigation(Collection<User> users, Collection<Product> products,
            ProductCategoryRegistry categories) {
        int choice = showWelcome();
        while (choice != 4) {
            switch (choice) {
                case 1:
                    showShoppingPage(products, categories);
                    break;
                case 2:
                    showCartInterface();
                    break;
                case 3:
                    showAccountSettings(users);
                    break;
                case 5:
                    showTransactionHistory(products);
                    break;
                case 6:
                    showDiscount();
                    break;
                default:
                    break;
            }
            choice = showWelcome();
        }
    }

    private int showWelcome() {
        System.out.println();
        System.out.println("Welcome back Customer " + customer.getUserName());
        while (true) {
            System.out.println("1) Shopping page");
            System.out.println("2) Your cart");
            System.out.println("3) Account settings");
            System.out.println("4) Log out");
            System.out.println("5) View transaction history");
            System.out.println("6) Apply a discount");
            int choice = sc.nextInt();
            sc.nextLine();
            if (choice >= 1 && choice <= 6) {
                return choice;
            }
        }
    }

    private void showDiscount() {
        System.out.println();
        System.out.println("Generating a discount value...");
        System.out.println(customer.applyDiscount(Discount.tryingToGetDiscount()));
        System.out.println("Updated cart total: $" + customerCart.getTotalPrice());
    }

    public void showTransactionHistory(Collection<Product> products) {
        System.out.println();
        System.out.println("Transaction history");
        if (customer.getCustomerTransactionHistory().getCollection().isEmpty()) {
            System.out.println("You have no orders yet.");
        }

        for (Order order : customer.getCustomerTransactionHistory().getCollection()) {
            showOrder(order);

            for (OrderLine line : order.getLines()) {
                // The admin may have removed the product since the purchase.
                products.findFirst(product -> product.getProductID() == line.getProductId())
                        .ifPresentOrElse(
                                this::askForRating,
                                () -> System.out.println(
                                        line.getLabel() + " is no longer sold, so it cannot be rated."));
            }
        }
    }

    private void showOrder(Order order) {
        List<String> rows = new ArrayList<>();
        rows.add("Customer: " + order.getOrderUsername());
        rows.add("");
        for (OrderLine line : order.getLines()) {
            rows.add(String.format("%-14.14s x%-3d %10s = %10s", line.getLabel(), line.getQuantity(),
                    ConsoleBox.money(line.getUnitPrice()), ConsoleBox.money(line.getLineTotal())));
        }
        rows.add("");
        rows.add(String.format("%-33s%10s", "Total paid:", ConsoleBox.money(order.getOrderAmount())));
        ConsoleBox.print("Order " + order.getOrderID(), rows);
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

    private void askForRating(Product purchasedProduct) {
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

    private int showProductRatings(Collection<Product> products) {
        while (true) {
            System.out.println("Enter a product number to see its ratings, or -1 to go back:");
            int productNumber = sc.nextInt();
            sc.nextLine();

            if (productNumber > 0 && productNumber <= products.getCollection().size()) {
                showRatingsOf(products.getCollection().get(productNumber - 1));
            } else if (productNumber == -1) {
                return 0;
            }
        }
    }


    public int showCartInterface() {
        int choice = -1;

        while (choice != 0) {
            System.out.println();
            System.out.println("Your cart");
            System.out.println("1) View cart");
            System.out.println("2) Proceed to checkout");
            System.out.println("0) Go back");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    CartMenu cartMenu = new CartMenu(customerCart, sc);
                    int cartChoice = -1;
                    while (cartChoice != 0) {
                        cartChoice = cartMenu.show();
                    }
                    break;

                case 2:
                    System.out.println("Proceeding to Checkout...");
                    PaymentCheckout.paymentMenu(customerCart, customer, sc, new Payment(sc));
                    break;

                case 0:
                    System.out.println("Going back to the previous menu.");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }

        return choice;
    }

    public void showAccountSettings(Collection<User> users) {
        boolean isValidChoice = false;

        while (!isValidChoice) {
            System.out.println();
            System.out.println("Account settings: choose what to change");
            System.out.println("1) Change username");
            System.out.println("2) Change password");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("Enter new username:");
                    if (!Auth.changeUsername(users, customer, sc.nextLine())) {
                        System.out.println("Username already exists. Please choose a different username.");
                    }
                    isValidChoice = true;
                    break;
                case 2:
                    System.out.println("Enter new password:");
                    customer.setUserPassword(passwords.read());
                    isValidChoice = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please choose again.");
                    break;
            }
        }
    }

    public int showShoppingPage(Collection<Product> products, ProductCategoryRegistry categories) {
        System.out.println();
        System.out.println("Welcome to the showroom. Search for a product, use filters, or view everything.");

        int choice = readShoppingChoice();
        switch (choice) {
            case 3:
                ProductView.printNumbered(products);
                showProductRatings(products);
                addToCartInterface(products);
                break;
            case 1:
                System.out.println("Enter all or part of the product label:");
                String searchInput = sc.nextLine();
                Collection<Product> matches = SearchProduct.search(searchInput, products);
                if (matches.getCollection().isEmpty()) {
                    System.out.println("No product label contains \"" + searchInput + "\".");
                } else {
                    ProductView.printNumbered(matches);
                    showProductRatings(matches);
                    addToCartInterface(matches);
                }
                break;
            case 2:
                Collection<Product> filteredProducts = promptForFilter(products, categories);

                if (filteredProducts == null)
                    System.out.println("No product(s) found");
                else {
                    ProductView.printNumbered(filteredProducts);
                    showProductRatings(filteredProducts);
                    addToCartInterface(filteredProducts);
                }
                break;
            case 4:
                System.out.println("Going back");
                break;
        }

        return choice;
    }

    // Asks again until the choice is 1 to 4, so the switch above needs no invalid branch.
    private int readShoppingChoice() {
        while (true) {
            System.out.println("1) Search for a product");
            System.out.println("2) Apply filters");
            System.out.println("3) View all products");
            System.out.println("4) Go back");
            int choice = sc.nextInt();
            sc.nextLine();
            if (choice >= 1 && choice <= 4) {
                return choice;
            }
        }
    }

    int addToCartInterface(Collection<Product> products) {
        int choice = readAddToCartChoice();

        switch (choice) {
            case 1:
                System.out.println("Enter the number of the product you want to add to your cart:");
                int productNumber = sc.nextInt();
                sc.nextLine();

                if (productNumber > 0 && productNumber <= products.getCollection().size()) {
                    addSelectedProduct(products.getCollection().get(productNumber - 1));
                } else {
                    System.out.println("Invalid product number. Please try again.");
                }
                break;
            case 0:
                System.out.println("Going back to the previous menu.");
                break;
            default:
                System.out.println("Invalid choice. Please try again.");
                break;
        }

        return choice;
    }


    private int readAddToCartChoice() {
        System.out.println();
        System.out.println("Add to cart: choose an action");
        System.out.println("1) Add a product to your cart");
        System.out.println("0) Go back");

        int choice = sc.nextInt();
        sc.nextLine();
        return choice;
    }

    private void addSelectedProduct(Product selectedProduct) {
        System.out.println("Enter the quantity you want to add:");
        int quantity = sc.nextInt();
        sc.nextLine();

        try {
            // Check before asking to confirm, so a rejected addition is never confirmed.
            customerCart.validateAddition(selectedProduct, quantity);

            System.out.println("Do you want to add " + quantity + " " + selectedProduct.getProductLabel()
                    + "(s) to your cart? (yes/no)");
            String addToCartChoice = sc.nextLine();

            if (!addToCartChoice.equalsIgnoreCase("yes")) {
                System.out.println("Product not added to cart.");
                return;
            }

            customerCart.addToCart(selectedProduct, quantity);
            System.out.println("Product added to cart successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private Collection<Product> promptForFilter(Collection<Product> products,
            ProductCategoryRegistry categories) {
        System.out.println("Choose filter options:");
        Map<Integer, String> options = new TreeMap<>();
        for (ProductCategoryDefinition definition : categories.definitions()) {
            options.put(definition.filterOption(), definition.filterLabel());
        }
        options.put(3, "Price range");
        options.put(4, "Ratings");
        for (Map.Entry<Integer, String> option : options.entrySet()) {
            System.out.println(option.getKey() + ") " + option.getValue());
        }

        int filterChoice = sc.nextInt();
        sc.nextLine();
        ProductCategoryDefinition category =
                categories.findByFilterOption(filterChoice).orElse(null);
        if (category != null) {
            return FilteredProducts.byCategory(products, category.code());
        }

        switch (filterChoice) {
            case 3:
                System.out.println("Enter minimum price:");
                float minPrice = sc.nextFloat();
                sc.nextLine();
                System.out.println("Enter maximum price:");
                float maxPrice = sc.nextFloat();
                sc.nextLine();
                return FilteredProducts.byPriceRange(products, minPrice, maxPrice);
            case 4:
                System.out.println("Enter minimum stars average:");
                float minStars = sc.nextFloat();
                sc.nextLine();
                System.out.println("Enter maximum stars average:");
                float maxStars = sc.nextFloat();
                sc.nextLine();
                return FilteredProducts.byRatingRange(products, minStars, maxStars);
            default:
                System.out.println("Invalid filter choice.");
                return null;
        }
    }
}
