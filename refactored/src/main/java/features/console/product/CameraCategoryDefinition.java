package features.console.product;

import java.util.Scanner;
import features.productManagement.Camera;
import features.productManagement.Product;

public class CameraCategoryDefinition implements ProductCategoryDefinition {
    @Override
    public String code() {
        return "CAM";
    }

    @Override
    public String filterLabel() {
        return "Cameras only";
    }

    @Override
    public int filterOption() {
        return 2;
    }

    @Override
    public Product create(ProductCommonData data, Scanner scanner) {
        System.out.print("Enter camera brand: ");
        String brand = scanner.nextLine();
        System.out.print("Enter camera lens: ");
        String lens = scanner.nextLine();

        return new Camera(data.label(), data.description(), data.discount(),
                data.quantity(), data.price(), brand, lens);
    }
}
