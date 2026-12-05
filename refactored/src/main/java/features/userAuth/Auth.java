package features.userAuth;

import features.utilityClasses.Collection;
import features.utilityClasses.PasswordInput;

import java.util.Scanner;

public class Auth {
    public static int findUser(Collection<User> users, String username, String password) {
        int index = -1;
        int i = 0;
        while (i < users.getCollection().size()) {
            if (users.getCollection().get(i).getUserName().equals(username)) {
                break;
            }
            i++;
        }

        if (i == users.getCollection().size()) {
            System.out.println("Account with such username doesn't exist");
            return index;
        }

        if (!users.getCollection().get(i).getUserPassword().equals(password)) {
            System.out.println("Incorrect password");
            return index;
        }
        return i;
    }

    private static boolean isUsernameUnique(Collection<User> users, String username) {
        for (User user : users.getCollection()) {
            if (user.getUserName().equals(username)) {
                return false;
            }
        }
        return true;
    }

    public static boolean changeUsername(Collection<User> users, User user, String newUsername) {
        if (!isUsernameUnique(users, newUsername)) {
            return false;
        }
        user.setUserName(newUsername);
        return true;
    }

    private static int createUser(Collection<User> users, String userType, Scanner sc,
            PasswordInput passwords) {
        System.out.println("Enter username: ");
        String userName = sc.nextLine();

        if (isUsernameUnique(users, userName)) {
            System.out.println("Enter password: ");
            String password = passwords.read();

            User newUser = null;
            if (userType.equals("Admin")) {
                newUser = new Admin(userName, password, 1);
            } else if (userType.equals("Customer")) {
                newUser = new Customer(userName, password, 0);
            }

            users.addCollectable(newUser);
            System.out.println("Account made successfully, you will be logged in");
            return users.getCollection().size() - 1;
        } else {
            System.out.println("Username already exists. Please choose a different username.");
            return -1;
        }
    }

    // Never close this scanner: it would close the keyboard for the whole app.
    public static int authMenu(Collection<User> users, Scanner sc, PasswordInput passwords) {
        boolean isValidChoice = false;
        int choice = -1;

        while (!isValidChoice) {
            System.out.println();
            System.out.println(
                    "Type '1' if you wish to Make a new account\nType '2' if you wish to LogIn to an existing account ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    int accountTypeChoice;
                    while (true) {
                        System.out.println(
                                "Type '1' if you wish to make an admin account\nType '2' if you wish to make a customer account ");
                        accountTypeChoice = sc.nextInt();
                        sc.nextLine();
                        if (accountTypeChoice == 1 || accountTypeChoice == 2) {
                            break;
                        }
                        System.out.println("Invalid choice. Try again");
                    }

                    String userType = (accountTypeChoice == 1) ? "Admin" : "Customer";
                    return createUser(users, userType, sc, passwords);

                case 2:
                    System.out.println("Enter username: ");
                    String userName = sc.nextLine();
                    System.out.println("Enter password: ");
                    String password = passwords.read();
                    isValidChoice = true;
                    return findUser(users, userName, password);

                default:
                    System.out.println("Invalid choice. Please choose again.");
                    break;
            }
        }

        return choice;
    }
}
