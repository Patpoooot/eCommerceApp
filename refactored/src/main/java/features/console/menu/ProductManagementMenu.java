package features.console.menu;

import features.userAuth.Admin;
import java.util.Scanner;
import features.console.product.ProductCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.console.product.ProductCommonData;
import features.productManagement.Product;
import features.utilityClasses.Collection;

public class ProductManagementMenu {
    private final Admin admin;
    private final Scanner sc;
    private final ProductCategoryRegistry categories;

    public ProductManagementMenu(Admin admin, Scanner sc, ProductCategoryRegistry categories) {
        this.admin = admin;
        this.sc = sc;
        this.categories = categories;
    }

    public void adminDashBoardProductManagement(Collection<Product> products) {
        System.out.println("Admin " + admin.getUserID() + " Dashboard/ProductManagement section");
        while (true) {
            System.out.println("1) List all products in the database");
            System.out.println("2) Remove a product");
            System.out.println("3) Add a new product");
            System.out.println("4) Modify a product");
            System.out.println("5) Go back");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    products.listCollection();
                    return;
                case 2:
                    removeSelectedProduct(products);
                    return;
                case 3:
                    // Unknown categories repeat this dashboard, as before.
                    if (promptForNewProduct(products)) {
                        return;
                    }
                    break;
                case 4:
                    modifySelectedProduct(products);
                    return;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice");
                    break;
            }
        }
    }

    private void removeSelectedProduct(Collection<Product> products) {
        System.out.println("Type Product's ID to remove");
        Product product = readKnownProduct(products);
        if (product != null) {
            products.removeCollectable(product);
        }
    }

    private void modifySelectedProduct(Collection<Product> products) {
        System.out.println("Enter product ID to modify");
        Product product = readKnownProduct(products);
        if (product != null) {
            product.modifyCollectable();
        }
    }

    // Null means the ID is unknown; the admin has already been told.
    private Product readKnownProduct(Collection<Product> products) {
        int productId = sc.nextInt();
        sc.nextLine();
        int index = products.findProductById(productId);
        if (index == -1) {
            System.out.println("No product with this ID. Nothing was changed.");
            return null;
        }
        return products.getCollection().get(index);
    }

    private boolean promptForNewProduct(Collection<Product> products) {
        System.out.println("Adding a new product:");
        ProductCommonData data = readCommonProductData();
        System.out.print("Enter product category (" + categories.categoryCodes() + "): ");
        String code = sc.nextLine();
        ProductCategoryDefinition definition = categories.findByCode(code).orElse(null);
        if (definition == null) {
            System.out.println("Invalid category. Please choose either "
                    + categories.categoryCodes() + ".");
            return false;
        }
        products.addCollectable(definition.create(data, sc));
        System.out.println("Product added successfully!");
        return true;
    }

    private ProductCommonData readCommonProductData() {
        System.out.print("Enter product label: ");
        String label = sc.nextLine();
        System.out.print("Enter product description: ");
        String description = sc.nextLine();
        System.out.print("Enter discount percentage: ");
        float discount = sc.nextFloat();
        sc.nextLine();
        System.out.print("Enter quantity in stock: ");
        int quantity = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter price: ");
        float price = sc.nextFloat();
        sc.nextLine();
        return new ProductCommonData(label, description, discount, quantity, price);
    }
}
