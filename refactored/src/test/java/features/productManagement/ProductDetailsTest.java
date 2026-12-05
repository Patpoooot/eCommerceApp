package features.productManagement;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import features.userAuth.Customer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductDetailsTest {
    // Price 100 with 10% off, 5 units in stock.
    private final Camera camera = new Camera("Canon", "Mirrorless", 10, 5, 100, "Canon", "50mm");

    @Test
    void cameraDetailsIncludeBrandLensAndDiscountedPrice() {
        assertEquals(List.of(
                "Category: Camera",
                "Description: Mirrorless",
                "Brand: Canon",
                "Lens: 50mm",
                "In stock: 5",
                "Price: $90.00 (10% off $100.00)",
                "Rating: not rated yet"), camera.details());
    }

    @Test
    void computerDetailsIncludeItsParts() {
        Computer computer = new Computer("asus", "Laptop", 0, 3, 1500, "i5", "gtx1050", "16gb");

        List<String> rows = computer.details();

        assertTrue(rows.containsAll(List.of("Category: Computer", "CPU: i5", "GPU: gtx1050", "RAM: 16gb",
                "Price: $1500.00")), rows.toString());
    }

    @Test
    void ratedProductShowsItsAverage() {
        new Customer("amina", "secret", 0).rate(camera, 3, "good");

        assertTrue(camera.details().contains("Rating: 3.0 of 4 (1 rating)"), camera.details().toString());
    }

    @Test
    void readingDetailsPrintsNothing() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        try {
            camera.details();
            camera.toString();
            camera.productCategory();
        } finally {
            System.setOut(originalOut);
        }

        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }
}
