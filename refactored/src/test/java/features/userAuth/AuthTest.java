package features.userAuth;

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
    void distinguishesUnknownUserFromIncorrectPassword() {
        assertEquals(Auth.LoginStatus.UNKNOWN_USERNAME, Auth.findUser(users, "nobody", "secret").status());
        assertEquals(Auth.LoginStatus.INCORRECT_PASSWORD, Auth.findUser(users, "amina", "wrong").status());
    }

    @Test
    void renamingToExistingUsernameIsRejected() {
        Customer second = new Customer("youssef", "second-password", 0);
        users.addCollectable(second);

        assertFalse(Auth.changeUsername(users, second, "amina"));

        assertEquals("youssef", second.getUserName());
        assertSame(second, Auth.findUser(users, "youssef", "second-password").user());
        assertEquals(Auth.LoginStatus.SUCCESS, Auth.findUser(users, "amina", "secret").status());
    }

    @Test
    void renamingToFreeUsernameIsAccepted() {
        Customer second = new Customer("youssef", "second-password", 0);
        users.addCollectable(second);

        assertTrue(Auth.changeUsername(users, second, "sara"));

        assertSame(second, Auth.findUser(users, "sara", "second-password").user());
    }
}
