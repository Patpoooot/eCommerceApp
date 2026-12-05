package features.search;

import java.util.Locale;

import features.utilityClasses.Collection;
import features.productManagement.Product;

public class SearchProduct {
    public static Collection<Product> search(String searchInput, Collection<Product> products) {
        String wanted = searchInput.toLowerCase(Locale.ROOT);
        Collection<Product> matches = new Collection<>();
        for (Product product : products.getCollection()) {
            if (product.getProductLabel().toLowerCase(Locale.ROOT).contains(wanted)) {
                matches.addCollectable(product);
            }
        }
        return matches;
    }
}
