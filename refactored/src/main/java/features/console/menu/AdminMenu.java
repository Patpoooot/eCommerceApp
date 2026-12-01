package features.console.menu;

import features.userAuth.Admin;
import features.userAuth.User;
import java.util.Scanner;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.utilityClasses.Collection;

public class AdminMenu {
    private final Admin admin;
    private final Scanner sc;
    private final UserModerationMenu moderationMenu;
    private final ProductManagementMenu productMenu;

    public AdminMenu(Admin admin, Scanner sc, ProductCategoryRegistry categories) {
        this.admin = admin;
        this.sc = sc;
        // Both screens use the existing scanner; neither closes it.
        this.moderationMenu = new UserModerationMenu(admin, sc);
        this.productMenu = new ProductManagementMenu(admin, sc, categories);
    }

    public boolean adminNavigation(int userIndex, Collection<User> users,
            Collection<Product> products) {
        while (adminLoggedInWelcome() != 2) {
            switch (adminDashBoardWelcome()) {
                case 1:
                    moderationMenu.adminDashBoardModeration(users);
                    break;
                case 2:
                    productMenu.adminDashBoardProductManagement(products);
                    break;
                default:
                    break;
            }
        }
        return true;
    }

    private int adminLoggedInWelcome() {
        System.out.println("Welcome back Admin " + admin.getUserName() + " " + admin.getUserID());
        while (true) {
            System.out.println("1) Access your dashboard");
            System.out.println("2) Log out");
            int choice = sc.nextInt();
            if (choice == 1 || choice == 2) {
                return choice;
            }
            System.out.println("invalid choice");
        }
    }

    private int adminDashBoardWelcome() {
        System.out.println("Admin " + admin.getUserID() + " Dashboard section");
        while (true) {
            System.out.println("1) Access the moderation section");
            System.out.println("2) Access the product management section");
            int choice = sc.nextInt();
            if (choice == 1 || choice == 2) {
                return choice;
            }
            System.out.println("invalid choice");
        }
    }
}
