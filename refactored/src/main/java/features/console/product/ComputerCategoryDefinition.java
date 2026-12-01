package features.console.product;

import java.util.Scanner;
import features.productManagement.Computer;
import features.productManagement.Product;

public class ComputerCategoryDefinition implements ProductCategoryDefinition {
    @Override
    public String code() {
        return "PC";
    }

    @Override
    public String filterLabel() {
        return "Computers only";
    }

    @Override
    public int filterOption() {
        return 1;
    }

    @Override
    public Product create(ProductCommonData data, Scanner scanner) {
        System.out.print("Enter CPU: ");
        String cpu = scanner.nextLine();
        System.out.print("Enter GPU: ");
        String gpu = scanner.nextLine();
        System.out.print("Enter RAM: ");
        String ram = scanner.nextLine();

        return new Computer(data.label(), data.description(), data.discount(),
                data.quantity(), data.price(), cpu, gpu, ram);
    }
}
