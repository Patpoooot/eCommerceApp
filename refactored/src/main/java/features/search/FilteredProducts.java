package features.search;

import features.productManagement.Product;
import features.utilityClasses.Collection;

public class FilteredProducts {
    public static Collection<Product> byCategory(Collection<Product> products, String categoryCode) {
        Collection<Product> result = new Collection<>();
        for (Product product : products.getCollection()) {
            if (product.categoryCode().equals(categoryCode)) {
                result.addCollectable(product);
            }
        }
        return result;
    }

    public static Collection<Product> byPriceRange(Collection<Product> products,
            float minPrice, float maxPrice) {
        Collection<Product> result = new Collection<>();
        for (Product product : products.getCollection()) {
            if (product.getProductPrice() >= minPrice && product.getProductPrice() <= maxPrice) {
                result.addCollectable(product);
            }
        }
        return result;
    }

    public static Collection<Product> byRatingRange(Collection<Product> products,
            float minAverage, float maxAverage) {
        Collection<Product> result = new Collection<>();
        for (Product product : products.getCollection()) {
            if (product.getAverageOfStars() >= minAverage
                    && product.getAverageOfStars() <= maxAverage) {
                result.addCollectable(product);
            }
        }
        return result;
    }
}
