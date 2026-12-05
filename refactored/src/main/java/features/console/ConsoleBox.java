package features.console;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ConsoleBox {
    // Java cannot read the terminal width: the indent centers the box in 80 columns.
    private static final int INDENT = 15;
    private static final int WIDTH = 50;
    private static final int INNER_WIDTH = WIDTH - 2;
    private static final int TEXT_WIDTH = INNER_WIDTH - 4;

    public static void print(String title, List<String> rows) {
        for (String line : lines(title, rows)) {
            System.out.println(line);
        }
        System.out.println();
    }

    // Locale.ROOT keeps the decimal point even on systems that use a comma.
    public static String money(float amount) {
        return String.format(Locale.ROOT, "$%.2f", amount);
    }

    public static List<String> lines(String title, List<String> rows) {
        String margin = " ".repeat(INDENT);
        String border = margin + "+" + "-".repeat(INNER_WIDTH) + "+";
        List<String> lines = new ArrayList<>();
        lines.add(border);
        lines.add(margin + "|" + centered(title) + "|");
        lines.add(border);
        for (String row : rows) {
            for (String part : wrapped(row)) {
                lines.add(margin + "|  " + part + " ".repeat(INNER_WIDTH - 2 - part.length()) + "|");
            }
        }
        lines.add(border);
        return lines;
    }

    private static String centered(String title) {
        String text = title.length() > INNER_WIDTH ? title.substring(0, INNER_WIDTH) : title;
        int left = (INNER_WIDTH - text.length()) / 2;
        return " ".repeat(left) + text + " ".repeat(INNER_WIDTH - text.length() - left);
    }

    // A row that fits keeps its own spacing, so columns built with String.format stay aligned.
    private static List<String> wrapped(String row) {
        List<String> parts = new ArrayList<>();
        if (row.length() <= TEXT_WIDTH) {
            parts.add(row);
            return parts;
        }
        String current = "";
        for (String word : row.split(" ")) {
            while (word.length() > TEXT_WIDTH) {
                if (!current.isEmpty()) {
                    parts.add(current);
                    current = "";
                }
                parts.add(word.substring(0, TEXT_WIDTH));
                word = word.substring(TEXT_WIDTH);
            }
            if (current.isEmpty()) {
                current = word;
            } else if (current.length() + 1 + word.length() <= TEXT_WIDTH) {
                current = current + " " + word;
            } else {
                parts.add(current);
                current = word;
            }
        }
        parts.add(current);
        return parts;
    }
}
