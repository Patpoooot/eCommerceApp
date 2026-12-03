package features.userAuth;

import java.util.Scanner;

import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthTest {
    private Collection<User> users;

    @BeforeEach
    void setUp() {
        users = new Collection<>();
        users.addCollectable(new Customer("amina", "secret", 0));
    }

    @Test
    void loginReadsTheGivenInput() {
        // Log in, username, password.
        int index = Auth.authMenu(users, new Scanner("2\namina\nsecret\n"));

        assertEquals(0, index);
    }

    @Test
    void registrationReadsTheGivenInput() {
        // New account, customer, username, password.
        int index = Auth.authMenu(users, new Scanner("1\n2\nsara\npw\n"));

        assertEquals(1, index);
        assertEquals("sara", users.getCollection().get(1).getUserName());
    }

    @Test
    void renamingToExistingUsernameIsRejected() {
        Customer second = new Customer("youssef", "second-password", 0);
        users.addCollectable(second);

        assertFalse(Auth.changeUsername(users, second, "amina"));

        assertEquals("youssef", second.getUserName());
        assertEquals(1, Auth.findUser(users, "youssef", "second-password"));
        assertEquals(0, Auth.findUser(users, "amina", "secret"));
    }

    @Test
    void renamingToFreeUsernameIsAccepted() {
        Customer second = new Customer("youssef", "second-password", 0);
        users.addCollectable(second);

        assertTrue(Auth.changeUsername(users, second, "sara"));

        assertEquals(1, Auth.findUser(users, "sara", "second-password"));
    }
}
