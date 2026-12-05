package features.console;

import java.io.Console;
import java.util.NoSuchElementException;

import features.utilityClasses.PasswordInput;

public class HiddenPasswordInput implements PasswordInput {
    private final Console console;

    public HiddenPasswordInput(Console console) {
        this.console = console;
    }

    @Override
    public String read() {
        char[] typed = console.readPassword();
        // Null means the input ended; the login menu ends the program on this exception, as with the scanner.
        if (typed == null) {
            throw new NoSuchElementException("The input ended.");
        }
        return new String(typed);
    }
}
