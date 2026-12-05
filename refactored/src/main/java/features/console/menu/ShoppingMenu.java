package features.console.menu;

import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

import features.console.ProductView;
import features.console.product.ProductCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.search.FilteredProducts;
import features.search.SearchProduct;
import features.shoppingCart.Cart;
import features.utilityClasses.Collection;

final class ShoppingMenu {
    private final Cart customerCart;
    private final Scanner sc;
    private final RatingMenu ratings;

    ShoppingMenu(Cart customerCart, Scanner sc, RatingMenu ratings) {
        this.customerCart = customerCart;
        this.sc = sc;
        this.ratings = ratings;
    }

    int showShoppingPage(Collection<Product> products, ProductCategoryRegistry categories) {
        System.out.println();
        System.out.println("Welcome to the showroom. Search for a product, use filters, or view everything.");

        int choice = readShoppingChoice();
        switch (choice) {
            case 3:
                ProductView.printNumbered(products);
                ratings.showProductRatings(products);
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
                    ratings.showProductRatings(matches);
                    addToCartInterface(matches);
                }
                break;
            case 2:
                Collection<Product> filteredProducts = promptForFilter(products, categories);

                if (filteredProducts == null) {
                    break;
                }
                if (filteredProducts.getCollection().isEmpty()) {
                    System.out.println("No products match this filter.");
                    break;
                }
                ProductView.printNumbered(filteredProducts);
                ratings.showProductRatings(filteredProducts);
                addToCartInterface(filteredProducts);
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
