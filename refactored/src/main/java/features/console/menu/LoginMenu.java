package features.console.menu;

import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;

import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.userAuth.Admin;
import features.userAuth.Auth;
import features.userAuth.Customer;
import features.userAuth.User;
import features.utilityClasses.Collection;
import features.utilityClasses.PasswordInput;

public class LoginMenu {
    private final Collection<User> users;
    private final Collection<Product> products;
    private final ProductCategoryRegistry categories;
    private final Scanner input;
    private final PasswordInput passwords;

    public LoginMenu(Collection<User> users, Collection<Product> products,
            ProductCategoryRegistry categories, Scanner input, PasswordInput passwords) {
        this.users = users;
        this.products = products;
        this.categories = categories;
        this.input = input;
        this.passwords = passwords;
    }

    public void run() {
        while (true) {
            try {
                int userIndex = Auth.authMenu(users, input, passwords);
                // Auth has already said why: unknown username, wrong password or taken username.
                if (userIndex == -1) {
                    System.out.println("Returning to the login menu.");
                    continue;
                }
                openSession(users.getCollection().get(userIndex));
            } catch (InputMismatchException e) {
                System.out.println("Please type a number. Returning to the login menu.");
                skipRestOfLine();
            } catch (NoSuchElementException e) {
                // The input ended, at the login menu or in the middle of a dialog.
                return;
            }
        }
    }

    private void openSession(User user) {
        if (user.getUserAccessLevel() == 1) {
            new AdminMenu((Admin) user, input, categories).showNavigation(users, products);
        } else {
            Customer customer = (Customer) user;
            new CustomerMenu(customer, customer.getCart(), input, passwords).showNavigation(users, products, categories);
        }
    }

    private void skipRestOfLine() {
        if (input.hasNextLine()) {
            input.nextLine();
        }
    }
}
