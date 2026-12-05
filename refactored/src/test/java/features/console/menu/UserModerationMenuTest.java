package features.console.menu;

import java.util.Scanner;

import features.userAuth.Admin;
import features.userAuth.Customer;
import features.userAuth.User;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserModerationMenuTest {
    private Admin admin;
    private Customer amina;
    private Collection<User> users;

    @BeforeEach
    void setUp() {
        admin = new Admin("admin", "secret", 1, "USER");
        amina = new Customer("amina", "secret", 0);
        users = new Collection<>();
        users.addCollectable(amina);
    }

    @Test
    void banningUnknownUserKeepsEveryAccount() {
        // 2 = ban a user, then an ID nobody has.
        new UserModerationMenu(admin, new Scanner("2\n-1\n")).adminDashBoardModeration(users);

        assertEquals(1, users.getCollection().size());
        assertTrue(amina == users.getCollection().get(0));
    }

    @Test
    void banningKnownUserRemovesIt() {
        new UserModerationMenu(admin, new Scanner("2\n" + amina.getUserID() + "\n")).adminDashBoardModeration(users);

        assertTrue(users.getCollection().isEmpty());
    }
}
