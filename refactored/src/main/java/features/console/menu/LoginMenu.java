package features.console.menu;

import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Optional;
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
                Optional<User> user = authMenu();
                if (user.isEmpty()) {
                    System.out.println("Returning to the login menu.");
                    continue;
                }
                openSession(user.orElseThrow());
            } catch (InputMismatchException e) {
                System.out.println("Please type a number. Returning to the login menu.");
                skipRestOfLine();
            } catch (NoSuchElementException e) {
                // The input ended, at the login menu or in the middle of a dialog.
                return;
            }
        }
    }

    Optional<User> authMenu() {
        while (true) {
            System.out.println();
            System.out.println("Type '1' if you wish to Make a new account\n"
                    + "Type '2' if you wish to LogIn to an existing account ");
            switch (readChoice()) {
                case 1:
                    return register();
                case 2:
                    return logIn();
                default:
                    System.out.println("Invalid choice. Please choose again.");
            }
        }
    }

    private Optional<User> register() {
        int accountType;
        while (true) {
            System.out.println("Type '1' if you wish to make an admin account\n"
                    + "Type '2' if you wish to make a customer account ");
            accountType = readChoice();
            if (accountType == 1 || accountType == 2) {
                break;
            }
            System.out.println("Invalid choice. Try again");
        }

        System.out.println("Enter username: ");
        String username = input.nextLine();
        if (!Auth.isUsernameUnique(users, username)) {
            System.out.println("Username already exists. Please choose a different username.");
            return Optional.empty();
        }

        System.out.println("Enter password: ");
        Optional<User> created = Auth.createUser(users, accountType == 1, username, passwords.read());
        if (created.isPresent()) {
            System.out.println("Account made successfully, you will be logged in");
        }
        return created;
    }

    private Optional<User> logIn() {
        System.out.println("Enter username: ");
        String username = input.nextLine();
        System.out.println("Enter password: ");
        Auth.LoginResult result = Auth.findUser(users, username, passwords.read());
        return switch (result.status()) {
            case SUCCESS -> Optional.of(result.user());
            case UNKNOWN_USERNAME -> {
                System.out.println("Account with such username doesn't exist");
                yield Optional.empty();
            }
            case INCORRECT_PASSWORD -> {
                System.out.println("Incorrect password");
                yield Optional.empty();
            }
        };
    }

    private int readChoice() {
        int choice = input.nextInt();
        input.nextLine();
        return choice;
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
