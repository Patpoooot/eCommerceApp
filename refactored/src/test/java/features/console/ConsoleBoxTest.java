package features.console;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleBoxTest {

    @Test
    void everyLineHasTheSameWidthAndIndent() {
        List<String> lines = ConsoleBox.lines("Order 1", List.of("Customer: amina", ""));

        for (String line : lines) {
            assertEquals(15 + 50, line.length(), line);
            assertTrue(line.startsWith(" ".repeat(15) + "+") || line.startsWith(" ".repeat(15) + "|"), line);
        }
    }

    @Test
    void titleIsCentered() {
        String titleLine = ConsoleBox.lines("Order 1", List.of()).get(1);

        int left = titleLine.indexOf("Order 1") - titleLine.indexOf('|') - 1;
        int right = titleLine.lastIndexOf('|') - (titleLine.indexOf("Order 1") + "Order 1".length());
        assertTrue(Math.abs(left - right) <= 1, titleLine);
    }

    // 60 characters cannot fit in one row, so the text continues on the next row.
    @Test
    void longTextWrapsInsideTheBox() {
        String feedback = "great camera with a sharp lens and a long lasting battery pack";

        List<String> lines = ConsoleBox.lines("Ratings", List.of(feedback));

        String joined = String.join(" ", lines);
        assertTrue(lines.size() > 5, "the feedback should take two rows");
        for (String word : feedback.split(" ")) {
            assertTrue(joined.contains(word), word);
        }
        for (String line : lines) {
            assertEquals(65, line.length(), line);
        }
    }
}
