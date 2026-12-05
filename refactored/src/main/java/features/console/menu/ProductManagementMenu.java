package features.console.menu;

import features.userAuth.Admin;
import java.util.Scanner;
import features.console.ProductView;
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
        while (true) {
            System.out.println();
            System.out.println("Admin dashboard / Product management");
            System.out.println("1) List all products in the database");
            System.out.println("2) Remove a product");
            System.out.println("3) Add a new product");
            System.out.println("4) Modify a product");
            System.out.println("5) Go back");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    ProductView.printWithIds(products);
                    break;
                case 2:
                    removeSelectedProduct(products);
                    break;
                case 3:
                    promptForNewProduct(products);
                    break;
                case 4:
                    modifySelectedProduct(products);
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice");
                    break;
            }
        }
    }

    private void removeSelectedProduct(Collection<Product> products) {
        System.out.println("Enter the ID of the product to remove:");
        Product product = readKnownProduct(products);
        if (product != null) {
            products.removeCollectable(product);
            System.out.println(product.getProductLabel() + " (ID " + product.getProductID() + ") was removed.");
        }
    }

    private void modifySelectedProduct(Collection<Product> products) {
        System.out.println("Enter the ID of the product to modify:");
        Product product = readKnownProduct(products);
        if (product != null) {
            try {
                editProduct(product);
            } catch (IllegalArgumentException e) {
                System.out.println("Product was not changed. " + e.getMessage());
            }
        }
    }

    private void editProduct(Product product) {
        while (true) {
            System.out.println("Choose what to modify:");
            System.out.println("1) Change price");
            System.out.println("2) Change quantity");
            System.out.println("3) Change description");
            System.out.println("4) Change discount percentage");
            System.out.println("5) Change label");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    System.out.println("Enter new price:");
                    float price = sc.nextFloat();
                    sc.nextLine();
                    product.setProductPrice(price);
                    return;
                case 2:
                    System.out.println("Enter new quantity:");
                    int quantity = sc.nextInt();
                    sc.nextLine();
                    product.setProductQuantity(quantity);
                    return;
                case 3:
                    System.out.println("Enter new description:");
                    product.setProductDesc(sc.nextLine());
                    return;
                case 4:
                    System.out.println("Enter new percentage:");
                    float discount = sc.nextFloat();
                    sc.nextLine();
                    product.setProductDiscountPercent(discount);
                    return;
                case 5:
                    System.out.println("Enter new label:");
                    product.setProductLabel(sc.nextLine());
                    return;
                default:
                    System.out.println("Invalid choice. Please choose again.");
                    break;
            }
        }
    }

    // Null means the ID is unknown; the admin has already been told.
    private Product readKnownProduct(Collection<Product> products) {
        int productId = sc.nextInt();
        sc.nextLine();
        Product product = products.findFirst(candidate -> candidate.getProductID() == productId)
                .orElse(null);
        if (product == null) {
            System.out.println("No product with this ID. Nothing was changed.");
        }
        return product;
    }

    private void promptForNewProduct(Collection<Product> products) {
        System.out.println("Adding a new product:");
        ProductCommonData data = readCommonProductData();
        System.out.print("Enter product category (" + categories.categoryCodes() + "): ");
        String code = sc.nextLine();
        ProductCategoryDefinition definition = categories.findByCode(code).orElse(null);
        if (definition == null) {
            System.out.println("Invalid category. Please choose either "
                    + categories.categoryCodes() + ".");
            return;
        }
        try {
            products.addCollectable(definition.create(data, sc));
            System.out.println("Product added successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Product was not added. " + e.getMessage());
        }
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
