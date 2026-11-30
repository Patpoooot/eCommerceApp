package support;

import java.lang.reflect.Field;
import java.util.Scanner;


/*

TestInput is a test helper that types answers automatically, so tests don’t wait for developer to enter them in the terminal.

*/

// Feeds prepared input to private scanners without changing application code.
public final class TestInput implements AutoCloseable {
    private final Field field;
    private final Object target;
    private final Object previous;
    private final Scanner replacement;

    public TestInput(Class<?> owner, String input) throws Exception {
        this(owner, null, input);
    }

    public TestInput(Object target, String input) throws Exception {
        this(target.getClass(), target, input);
    }

    private TestInput(Class<?> owner, Object target, String input) throws Exception {
        field = owner.getDeclaredField("sc");
        field.setAccessible(true);
        this.target = target;
        previous = field.get(target);
        replacement = new Scanner(input);
        field.set(target, replacement);
    }

    @Override
    public void close() throws Exception {
        // Restore the previous scanner so tests do not affect each other.
        field.set(target, previous);
        replacement.close();
    }
}
