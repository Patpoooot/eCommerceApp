package features.console.menu;

import features.userAuth.Customer;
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
import features.shoppingCart.Cart;
import features.console.menu.CartMenu;

public class CustomerMenu {
    private final Customer customer;
    private final Cart customerCart;
    private final Scanner sc;

    public CustomerMenu(Customer customer, Cart customerCart, Scanner sc) {
        this.customer = customer;
        this.customerCart = customerCart;
        this.sc = sc;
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
                    PaymentCheckout.paymentMenu(customerCart, customer);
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
                promptToviewProductRatings = customer.viewProductRatingsInterface(products);
                promptToAddToCart = customer.addToCartInterface(products);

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

                    promptToviewProductRatings = customer.viewProductRatingsInterface(foundProduct);
                    promptToAddToCart = customer.addToCartInterface(foundProduct);
                }
                break;
            case 2:
                Collection<Product> filteredProducts = promptForFilter(products, categories);

                if (filteredProducts == null)
                    System.out.println("No product(s) found");
                else {
                    filteredProducts.listCollection();

                    promptToviewProductRatings = customer.viewProductRatingsInterface(filteredProducts);
                    promptToAddToCart = customer.addToCartInterface(filteredProducts);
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
