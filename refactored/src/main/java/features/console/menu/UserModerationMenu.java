package features.console.menu;

import features.console.ConsoleBox;
import features.userAuth.Admin;
import features.userAuth.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import features.utilityClasses.Collection;

public class UserModerationMenu {
    private final Admin admin;
    private final Scanner sc;

    public UserModerationMenu(Admin admin, Scanner sc) {
        this.admin = admin;
        this.sc = sc;
    }

    public void adminDashBoardModeration(Collection<User> users) {
        while (true) {
            System.out.println();
            System.out.println("Admin dashboard / Moderation");
            System.out.println("1) List all users in the database");
            System.out.println("2) Ban a user");
            System.out.println("3) Go back");
            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    listUsers(users);
                    break;
                case 2:
                    banSelectedUser(users);
                    break;
                case 3:
                    return;
                default:
                    System.out.println("Invalid choice");
                    break;
            }
        }
    }

    private void banSelectedUser(Collection<User> users) {
        System.out.println("Enter the ID of the user to ban:");
        int userId = sc.nextInt();
        User user = users.findFirst(candidate -> candidate.getUserID() == userId)
                .orElse(null);
        if (user == null) {
            System.out.println("No user with this ID. Nothing was changed.");
            return;
        }
        users.removeCollectable(user);
        System.out.println(user.getUserName() + " (ID " + user.getUserID() + ") was banned.");
    }

    // Passwords are never listed.
    private void listUsers(Collection<User> users) {
        List<String> customers = new ArrayList<>();
        List<String> admins = new ArrayList<>();
        for (User user : users.getCollection()) {
            String row = String.format("ID %-5d %s", user.getUserID(), user.getUserName());
            if (user.getUserAccessLevel() == 1) {
                admins.add(row);
            } else {
                customers.add(row);
            }
        }
        ConsoleBox.print("Customers (" + customers.size() + ")", rowsOrNone(customers));
        ConsoleBox.print("Admins (" + admins.size() + ")", rowsOrNone(admins));
    }

    private List<String> rowsOrNone(List<String> rows) {
        if (rows.isEmpty()) {
            return List.of("None.");
        }
        return rows;
    }
}
