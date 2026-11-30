import features.userAuth.Auth;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AppTest {
    // App.main has no exit command. This test-only Error ends its loop safely;
    // the application's catch(Exception) deliberately cannot swallow it.
    private static class StopApplication extends Error { }

    @Test
    void failedAuthenticationDoesNotTriggerGenericExceptionHandler() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream previous = System.out;

        try (PrintStream captured = new PrintStream(output);
             MockedStatic<Auth> auth = mockStatic(Auth.class)) {
            auth.when(() -> Auth.authMenu(any()))
                .thenReturn(-1)
                .thenThrow(new StopApplication());
            System.setOut(captured);

            assertThrows(StopApplication.class, () -> App.main(new String[0]));
        } finally {
            System.setOut(previous);
        }

        // An ordinary login failure should be handled without indexing at -1.
        assertFalse(output.toString().contains("Error //"),
                "App sends failed authentication into its generic exception handler");
    }
}
