package features.userAuth;

import java.util.Scanner;
import features.console.menu.AdminMenu;
import features.productManagement.Product;
import features.utilityClasses.Collection;

public class Admin extends User {
    private Scanner sc = new Scanner(System.in);
    private String worksOnCategory;

    public Admin(String userName, String userPassword, int userAccessLevel, String category) {
        super(userName, userPassword, userAccessLevel);
        worksOnCategory = category;
    }

    public boolean adminNavigation(int userIndex, Collection<User> users,
            Collection<Product> products) {
        AdminMenu menu = new AdminMenu(this, sc);
        return menu.adminNavigation(userIndex, users, products);
    }
}
