package features.console.menu;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import features.console.product.CameraCategoryDefinition;
import features.console.product.ComputerCategoryDefinition;
import features.console.product.ProductCategoryRegistry;
import features.productManagement.Product;
import features.userAuth.Admin;
import features.userAuth.Auth;
import features.userAuth.Customer;
import features.userAuth.User;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class LoginMenuTest {
    private Customer amina;
    private Collection<User> users;
    private ProductCategoryRegistry categories;

    @BeforeEach
    void setUp() {
        amina = new Customer("amina", "secret", 0);
        users = new Collection<>();
        users.addCollectable(amina);
        categories = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));
    }

    private LoginMenu menuWithInput(String input) {
        Scanner sc = new Scanner(input);
        return new LoginMenu(users, new Collection<Product>(), categories, sc, () -> sc.nextLine());
    }

    @Test
    void loginReadsTheGivenInput() {
        assertSame(amina, menuWithInput("2\namina\nsecret\n").authMenu().orElseThrow());
    }

    @Test
    void registrationReadsTheGivenInput() {
        User created = menuWithInput("1\n2\nsara\npw\n").authMenu().orElseThrow();

        assertEquals("sara", created.getUserName());
        assertSame(created, Auth.findUser(users, "sara", "pw").user());
    }

    @Test
    void loginTakesThePasswordFromThePasswordInput() {
        LoginMenu menu = new LoginMenu(users, new Collection<>(), categories,
                new Scanner("2\namina\n"), () -> "secret");

        assertSame(amina, menu.authMenu().orElseThrow());
    }

    @Test
    void registrationTakesThePasswordFromThePasswordInput() {
        LoginMenu menu = new LoginMenu(users, new Collection<>(), categories,
                new Scanner("1\n2\nsara\n"), () -> "hidden");

        User created = menu.authMenu().orElseThrow();

        assertSame(created, Auth.findUser(users, "sara", "hidden").user());
    }

    @Test
    void registrationRejectsATakenUsernameBeforeReadingAPassword() {
        LoginMenu menu = new LoginMenu(users, new Collection<>(), categories,
                new Scanner("1\n2\namina\n"), () -> fail("Registration should skip the password prompt"));

        assertTrue(menu.authMenu().isEmpty());
        assertEquals(1, users.getCollection().size());
    }

    @Test
    void failedLoginReturnsToLoginMenu() {
        // Wrong password, then a correct login that changes the password and logs out.
        menuWithInput("2\namina\nwrong\n2\namina\nsecret\n3\n2\nnewpass\n4\n").run();

        assertEquals("newpass", amina.getUserPassword());
    }

    @Test
    void unknownUsernameReturnsToLoginMenu() {
        menuWithInput("2\nnobody\nx\n2\namina\nsecret\n3\n2\nnewpass\n4\n").run();

        assertEquals("newpass", amina.getUserPassword());
    }

    @Test
    void letterInsteadOfNumberReturnsToLoginMenu() {
        menuWithInput("abc\n2\namina\nsecret\n3\n2\nnewpass\n4\n").run();

        assertEquals("newpass", amina.getUserPassword());
    }

    @Test
    void adminLoginOpensTheAdminMenu() {
        users.addCollectable(new Admin("omar", "secret", 1));

        // Log in as omar, open dashboard, moderation, ban amina, go back, then log out.
        menuWithInput("2\nomar\nsecret\n1\n1\n2\n" + amina.getUserID() + "\n3\n2\n").run();

        assertFalse(users.getCollection().contains(amina));
    }

    // On a keyboard, a menu that waits for input before printing looks frozen.
    @Test
    void loginPromptIsShownBeforeAnyInputIsRead() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            menuWithInput("").run();
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Make a new account"));
    }

    @Test
    void menuEndsWhenInputEndsInTheMiddleOfADialog() {
        // The password line is missing.
        menuWithInput("2\namina\n").run();

        assertEquals("secret", amina.getUserPassword());
    }
}
