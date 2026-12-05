package features.console.menu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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
        admin = new Admin("admin", "secret", 1);
        amina = new Customer("amina", "secret", 0);
        users = new Collection<>();
        users.addCollectable(amina);
    }

    // 1 = list all users, 3 = go back.
    @Test
    void listingUsersDisplaysAccountDetailsWithoutPasswords() {
        String listing = outputOf("1\n3\n");

        assertTrue(listing.contains("Customers (1)"), listing);
        assertTrue(listing.contains("ID " + amina.getUserID()), listing);
        assertTrue(listing.contains("amina"), listing);
        assertFalse(listing.contains("Password"), listing);
        assertFalse(listing.contains(amina.getUserPassword()), listing);
    }

    @Test
    void banningUnknownUserKeepsEveryAccount() {
        // 2 = ban a user, then an ID nobody has, 3 = go back.
        new UserModerationMenu(admin, new Scanner("2\n-1\n3\n")).adminDashBoardModeration(users);

        assertEquals(1, users.getCollection().size());
        assertTrue(amina == users.getCollection().get(0));
    }

    @Test
    void banningKnownUserRemovesItAndSaysSo() {
        String output = outputOf("2\n" + amina.getUserID() + "\n3\n");

        assertTrue(users.getCollection().isEmpty());
        assertTrue(output.contains("amina (ID " + amina.getUserID() + ") was banned."), output);
    }

    // 1 = list all users, 3 = go back.
    @Test
    void userListIsSplitByRoleAndHidesPasswords() {
        users.addCollectable(admin);

        String output = outputOf("1\n3\n");

        int customers = output.indexOf("Customers");
        int admins = output.indexOf("Admins");
        assertTrue(customers >= 0 && admins > customers, output);
        assertTrue(output.indexOf("amina") > customers && output.indexOf("amina") < admins, output);
        assertTrue(output.indexOf("ID " + admin.getUserID()) > admins, output);
        assertFalse(output.contains("secret"), output);
    }

    // 1 = list, 2 = ban amina, 3 = go back: both actions in one visit.
    @Test
    void sectionStaysOpenUntilGoBack() {
        outputOf("1\n2\n" + amina.getUserID() + "\n3\n");

        assertTrue(users.getCollection().isEmpty());
    }

    private String outputOf(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            new UserModerationMenu(admin, new Scanner(input)).adminDashBoardModeration(users);
        } finally {
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }
}
