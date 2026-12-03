package features.userAuth;

import features.console.menu.AdminMenu;
import java.util.Scanner;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.utilityClasses.Collection;

public class Admin extends User {
    private String worksOnCategory;

    public Admin(String userName, String userPassword, int userAccessLevel, String category) {
        super(userName, userPassword, userAccessLevel);
        worksOnCategory = category;
    }

    public boolean adminNavigation(int userIndex, Collection<User> users,
            Collection<Product> products, ProductCategoryRegistry categories, Scanner input) {
        AdminMenu menu = new AdminMenu(this, input, categories);
        return menu.adminNavigation(userIndex, users, products);
    }
}
