package features.console.product;

import java.util.Scanner;
import features.productManagement.Camera;
import features.productManagement.Computer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductCategoryDefinitionTest {
    @Test
    void computerCreationKeepsCommonAndSpecificFieldsAndScannerPosition() {
        ProductCommonData data = new ProductCommonData("Asus", "Computer", 10, 5, 500);
        try (Scanner input = new Scanner("i5\nGTX\n16GB\nremaining\n")) {
            Computer product = (Computer) new ComputerCategoryDefinition().create(data, input);

            assertAll(
                    () -> assertEquals("Asus", product.getProductLabel()),
                    () -> assertEquals("Computer", product.getProductDesc()),
                    () -> assertEquals(10f, product.getProductDiscountPercent(), 0.001f),
                    () -> assertEquals(5, product.getProductQuantity()),
                    () -> assertEquals(500f, product.getProductPrice(), 0.001f),
                    () -> assertEquals("i5", product.getComputerCPU()),
                    () -> assertEquals("GTX", product.getComputerGPU()),
                    () -> assertEquals("16GB", product.getComputerRAM()),
                    () -> assertEquals("PC", product.categoryCode()));
            assertEquals("remaining", input.nextLine());
        }
    }

    @Test
    void cameraCreationKeepsCommonAndSpecificFieldsAndScannerPosition() {
        ProductCommonData data = new ProductCommonData("Canon", "Camera", 20, 3, 100);
        try (Scanner input = new Scanner("Canon\n50mm\nremaining\n")) {
            Camera product = (Camera) new CameraCategoryDefinition().create(data, input);

            assertAll(
                    () -> assertEquals("Canon", product.getProductLabel()),
                    () -> assertEquals("Camera", product.getProductDesc()),
                    () -> assertEquals(20f, product.getProductDiscountPercent(), 0.001f),
                    () -> assertEquals(3, product.getProductQuantity()),
                    () -> assertEquals(100f, product.getProductPrice(), 0.001f),
                    () -> assertEquals("Canon", product.getCameraBrand()),
                    () -> assertEquals("50mm", product.getCameraLens()),
                    () -> assertEquals("CAM", product.categoryCode()));
            assertEquals("remaining", input.nextLine());
        }
    }
}
