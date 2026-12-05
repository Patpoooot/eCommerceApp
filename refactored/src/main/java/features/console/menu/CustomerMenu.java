package features.console.menu;

import features.userAuth.Auth;
import features.userAuth.Customer;
import features.userAuth.User;
import java.util.Scanner;
import java.util.Map;
import java.util.TreeMap;
import features.console.product.ProductCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.search.FilteredProducts;
import features.search.SearchProduct;
import features.utilityClasses.Collection;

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

    public CustomerMenu(Customer customer, Cart customerCart, Scanner sc) {
        this.customer = customer;
        this.customerCart = customerCart;
        this.sc = sc;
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
        System.out.println("Welcome back Customer " + customer.getUserName() + " " + customer.getUserID());
        while (true) {
            System.out.println("1) Shopping page");
            System.out.println("2)Your cart");
            System.out.println("3) Account settings");
            System.out.println("4) Log out");
            System.out.println("5) View transaction history");
            System.out.println("6) apply a discount");
            int choice = sc.nextInt();
            sc.nextLine();
            if (choice >= 1 && choice <= 6) {
                return choice;
            }
        }
    }

    private void showDiscount() {
        System.out.println("Generating a discount value");
        System.out.println(customer.applyDiscount(Discount.tryingToGetDiscount()));
        System.out.println("Updated Cart Total: $" + customerCart.getTotalPrice());
    }

    public void showTransactionHistory(Collection<Product> products) {
        System.out.println("Transaction History:");

        for (Order order : customer.getCustomerTransactionHistory().getCollection()) {
            System.out.println(order);
            System.out.println("-----------------------------");

            for (OrderLine line : order.getLines()) {
                // The admin may have removed the product since the purchase.
                int index = products.findProductById(line.getProductId());
                if (index == -1) {
                    System.out.println(line.getLabel() + " is no longer sold, so it cannot be rated.");
                } else {
                    askForRating(products.getCollection().get(index));
                }
            }
        }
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
            System.out.println("Enter the number of the product you want to view ratings for enter -1 to exit:");
            int productNumber = sc.nextInt();
            sc.nextLine();

            if (productNumber > 0 && productNumber <= products.getCollection().size()) {
                products.getCollection().get(productNumber - 1).getCustomerRatings().listCollection();
            } else if (productNumber == -1) {
                return 0;
            }
        }
    }

    private int showProductRatings(Product product) {
        while (true) {
            System.out.println("Enter the number of the product you want to view ratings for enter -1 to exit:");
            int productNumber = sc.nextInt();
            sc.nextLine();

            if (productNumber == 1) {
                product.getCustomerRatings().listCollection();
            } else if (productNumber == -1) {
                return 0;
            }
        }
    }

    public int showCartInterface() {
        int choice = -1;

        while (choice != 0) {
            System.out.println("Customer Cart Interface:");
            System.out.println("1. View Cart");
            System.out.println("2. Proceed to Checkout");
            System.out.println("0. Go back");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    // Reuse the same scanner for the cart menu.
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
            System.out.println("Choose what to modify:");
            System.out.println("1) Change username");
            System.out.println("2) Change password");
            int choice = sc.nextInt();
            sc.nextLine(); // Consume the newline character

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
                    customer.setUserPassword(sc.nextLine());
                    isValidChoice = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please choose again.");
                    break;
            }
        }
    }

    public int showShoppingPage(Collection<Product> products, ProductCategoryRegistry categories) {
        System.out.println(
                "Welcome to the showroom ,You can choose to search for products or apply filters for auto searching");

        boolean isValidChoice = false;
        int choice = -1;
        while (!isValidChoice) {

            System.out.println("1)Search for a specific product: ");
            System.out.println("2)Apply filters for auto-searching");
            System.out.println("3) view all products");
            System.out.println("4) go back");
            choice = sc.nextInt();
            sc.nextLine();
            if (!(choice != 1 && choice != 2 && choice != 3 && choice != 4))
                isValidChoice = true;
        }
        int promptToAddToCart;
        int promptToviewProductRatings;
        switch (choice) {

            case 3:
                products.listCollection();
                promptToviewProductRatings = showProductRatings(products);
                promptToAddToCart = addToCartInterface(products);

                break;
            case 1:
                String searchInput = "";
                System.out.println("Enter the label for the product you're looking for");
                searchInput = sc.nextLine();
                Product foundProduct = SearchProduct.search(searchInput, products);
                if (foundProduct == null)
                    System.out.println("No product(s) found");
                else {
                    foundProduct.productInfo();

                    promptToviewProductRatings = showProductRatings(foundProduct);
                    promptToAddToCart = addToCartInterface(foundProduct);
                }
                break;
            case 2:
                Collection<Product> filteredProducts = promptForFilter(products, categories);

                if (filteredProducts == null)
                    System.out.println("No product(s) found");
                else {
                    filteredProducts.listCollection();

                    promptToviewProductRatings = showProductRatings(filteredProducts);
                    promptToAddToCart = addToCartInterface(filteredProducts);
                }
                break;
            case 4:
                System.out.println("Going back");
                break;
            default:
                System.out.println("Invalid choice");
                break;
        }

        return choice;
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

    int addToCartInterface(Product product) {
        int choice = readAddToCartChoice();

        switch (choice) {
            case 1:
                // Preserve the existing dialog: the number is asked but not used.
                System.out.println("Enter the number of the product you want to add to your cart:");
                sc.nextInt();
                sc.nextLine();

                addSelectedProduct(product);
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
        System.out.println("Adding Items to Cart Interface");
        System.out.println("Choose an action:");
        System.out.println("1. Add a product to your cart");
        System.out.println("0. Go back");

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
