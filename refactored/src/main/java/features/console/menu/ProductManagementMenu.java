package features.console.menu;
import features.userAuth.Admin;
import java.util.Scanner;
import features.productManagement.Camera;
import features.productManagement.Computer;
import features.productManagement.Product;
import features.utilityClasses.Collection;
public class ProductManagementMenu {
    private final Admin admin;
    private final Scanner sc;
    public ProductManagementMenu(Admin admin, Scanner sc) { this.admin = admin; this.sc = sc; }
    public void adminDashBoardProductManagement(int userIndex, Collection<Product> products) {
        System.out.println("Admin " + admin.getUserID() + " Dashboard/ProductManagement section");
        boolean isValidChoice = false;
        int choice = -1;
        while (!isValidChoice) {
            System.out.println("1) List all products in the database");
            System.out.println("2) Remove a product");
            System.out.println("3) Add a new product");
            System.out.println("4) Modify a product");
            System.out.println("5) Go back");
            choice = sc.nextInt();
            sc.nextLine(); // Consume the newline character

            switch (choice) {
                case 1:
                    products.listCollection();
                    isValidChoice = true;
                    break;
                case 2:
                    System.out.println("Type Product's ID to remove");
                    int productIdToRemove = sc.nextInt();
                    sc.nextLine(); // Consume the newline character
                    products.removeCollectable(
                            products.getCollection().get(products.findProductById(productIdToRemove)));
                    isValidChoice = true;
                    break;
                case 3:
                    System.out.println("Adding a new product:");

                    System.out.print("Enter product label: ");
                    String label = sc.nextLine();

                    System.out.print("Enter product description: ");
                    String description = sc.nextLine();

                    System.out.print("Enter discount percentage: ");
                    float discount = sc.nextFloat();
                    sc.nextLine(); // Consume the newline character

                    System.out.print("Enter quantity in stock: ");
                    int quantity = sc.nextInt();
                    sc.nextLine(); // Consume the newline character

                    System.out.print("Enter price: ");
                    float price = sc.nextFloat();
                    sc.nextLine(); // Consume the newline character

                    System.out.print("Enter product category (PC or CAM): ");
                    String category = sc.nextLine();

                    Product newProduct;

                    if (category.equalsIgnoreCase("PC")) {
                        System.out.print("Enter CPU: ");
                        String cpu = sc.nextLine();

                        System.out.print("Enter GPU: ");
                        String gpu = sc.nextLine();

                        System.out.print("Enter RAM: ");
                        String ram = sc.nextLine();

                        newProduct = new Computer(label, description, discount, quantity, price, cpu, gpu, ram);
                    } else if (category.equalsIgnoreCase("CAM")) {
                        System.out.print("Enter camera brand: ");
                        String brand = sc.nextLine();

                        System.out.print("Enter camera lens: ");
                        String lens = sc.nextLine();

                        newProduct = new Camera(label, description, discount, quantity, price, brand, lens);
                    } else {
                        System.out.println("Invalid category. Please choose either PC or CAM.");
                        break;
                    }

                    products.addCollectable(newProduct);
                    System.out.println("Product added successfully!");
                    isValidChoice = true;
                    break;
                case 4:
                    System.out.println("Enter product ID to modify");
                    int productIdToModify = sc.nextInt();
                    sc.nextLine(); // Consume the newline character
                    products.getCollection().get(products.findProductById(productIdToModify)).modifyCollectable();
                    isValidChoice = true;
                    break;
                case 5:
                    isValidChoice = true;
                    break;
                default:
                    System.out.println("Invalid choice");
                    break;
            }
        }
        return;
    }
}
