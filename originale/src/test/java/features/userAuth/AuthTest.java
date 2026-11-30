package features.userAuth;

import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthTest {
    private Collection<User> users;
    private Customer customer;

    @BeforeEach
    void setUp() {
        users = new Collection<>();
        customer = new Customer("amina", "secret", 0);
        users.addCollectable(customer);
    }

    @ParameterizedTest
    // Cover correct credentials, wrong password, unknown and empty usernames.
    @CsvSource({
        "amina, secret, 0",
        "amina, wrong, -1",
        "unknown, secret, -1",
        "'', secret, -1"
    })
    void loginChecksCredentials(String username, String password,
                               int expected) {
        assertEquals(expected, Auth.findUser(users, username, password));
    }

    @Test
    void emptyDatabaseRejectsLogin() {
        assertEquals(-1, Auth.findUser(
                new Collection<>(), "amina", "secret"));
    }

    @Test
    void passwordChangeRejectsOldPassword() {
        customer.setUserPassword("new-password");

        assertEquals(-1, Auth.findUser(users, "amina", "secret"));
        assertEquals(0, Auth.findUser(users, "amina", "new-password"));
    }

    @Test
    void renamingToExistingUsernameMustNotMakeAccountInaccessible() {
        Customer second = new Customer("youssef", "second-password", 0);
        users.addCollectable(second);

        second.setUserName(customer.getUserName());

        // The second account must remain reachable with its own credentials.
        assertEquals(1, Auth.findUser(users, second.getUserName(), "second-password"));
    }
}
