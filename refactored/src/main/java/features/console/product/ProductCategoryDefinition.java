package features.console.product;

import java.util.Scanner;
import features.productManagement.Product;

public interface ProductCategoryDefinition {
    String code();

    String filterLabel();

    int filterOption();

    Product create(ProductCommonData data, Scanner scanner);
}
