package features.console.product;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class ProductCategoryRegistry {
    private final List<ProductCategoryDefinition> definitions;

    public ProductCategoryRegistry(List<ProductCategoryDefinition> definitions) {
        Set<String> codes = new HashSet<>();
        Set<Integer> options = new HashSet<>();

        for (ProductCategoryDefinition definition : definitions) {
            String code = definition.code();
            if (code == null || code.isBlank()) {
                throw new IllegalArgumentException("Category code is required.");
            }
            if (!codes.add(code.toUpperCase(Locale.ROOT))) {
                throw new IllegalArgumentException("Duplicate category code: " + code);
            }

            int option = definition.filterOption();
            // Preserve the existing price and rating filter numbers.
            if (option <= 0 || option == 3 || option == 4) {
                throw new IllegalArgumentException("Invalid category filter option: " + option);
            }
            if (!options.add(option)) {
                throw new IllegalArgumentException("Duplicate category filter option: " + option);
            }
        }

        this.definitions = List.copyOf(definitions);
    }

    public List<ProductCategoryDefinition> definitions() {
        return definitions;
    }

    public Optional<ProductCategoryDefinition> findByCode(String code) {
        return definitions.stream()
                .filter(definition -> definition.code().equalsIgnoreCase(code))
                .findFirst();
    }

    public Optional<ProductCategoryDefinition> findByFilterOption(int option) {
        return definitions.stream()
                .filter(definition -> definition.filterOption() == option)
                .findFirst();
    }

    public String categoryCodes() {
        return definitions.stream()
                .map(ProductCategoryDefinition::code)
                .collect(Collectors.joining(" or "));
    }
}
