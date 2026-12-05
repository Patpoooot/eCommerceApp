package features.console.menu;

import features.userAuth.Admin;
import features.userAuth.User;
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
        System.out.println("Admin " + admin.getUserID() + " Dashboard/Moderation section");
        while (true) {
            System.out.println("1) List all users in the database");
            System.out.println("2) Ban a user");
            System.out.println("3) go back");
            int choice = sc.nextInt();
            switch (choice) {
                case 1:
                    users.listCollection();
                    return;
                case 2:
                    banSelectedUser(users);
                    return;
                case 3:
                    return;
                default:
                    System.out.println("Invalid choice");
                    break;
            }
        }
    }

    private void banSelectedUser(Collection<User> users) {
        System.out.println("Type User's ID to ban");
        int index = users.findUserById(sc.nextInt());
        if (index == -1) {
            System.out.println("No user with this ID. Nothing was changed.");
            return;
        }
        users.removeCollectable(users.getCollection().get(index));
    }
}
