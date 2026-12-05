package features.console.product;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import features.productManagement.Product;
import features.search.FilteredProducts;
import features.utilityClasses.Collection;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ProductCategoryRegistryTest {
    private ProductCategoryRegistry registry() {
        return new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PC", "pc", "Pc"})
    void categoryLookupIgnoresCase(String code) {
        assertEquals("PC", registry().findByCode(code).orElseThrow().code());
    }

    @Test
    void preservesExistingOrderAndFilterNumbers() {
        ProductCategoryRegistry registry = registry();
        assertEquals("PC or CAM", registry.categoryCodes());
        assertEquals("PC", registry.findByFilterOption(1).orElseThrow().code());
        assertEquals("CAM", registry.findByFilterOption(2).orElseThrow().code());
        assertTrue(registry.findByCode("UNKNOWN").isEmpty());
        assertTrue(registry.findByFilterOption(3).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 3, 4})
    void rejectsInvalidAndReservedOptions(int option) {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductCategoryRegistry(List.of(new StubDefinition("X", option))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " "})
    void rejectsBlankCodes(String code) {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductCategoryRegistry(List.of(new StubDefinition(code, 5))));
    }

    @Test
    void rejectsCaseInsensitiveDuplicateCodes() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductCategoryRegistry(List.of(
                        new StubDefinition("PC", 1), new StubDefinition("pc", 5))));
    }

    @Test
    void rejectsDuplicateOptions() {
        assertThrows(IllegalArgumentException.class,
                () -> new ProductCategoryRegistry(List.of(
                        new StubDefinition("PC", 1), new StubDefinition("CAM", 1))));
    }

    @Test
    void protectsRegisteredListFromOutsideChanges() {
        List<ProductCategoryDefinition> definitions = new ArrayList<>(registry().definitions());
        ProductCategoryRegistry registry = new ProductCategoryRegistry(definitions);
        definitions.clear();

        assertEquals(2, registry.definitions().size());
        assertThrows(UnsupportedOperationException.class, () -> registry.definitions().clear());
    }

    @Test
    void newCategoryCanBeRegisteredAndFilteredWithoutChangingSharedCode() {
        // A hypothetical category exists only in this test, not in the application.
        StubDefinition phone = new StubDefinition("PHONE", 5);
        ProductCategoryRegistry registry = new ProductCategoryRegistry(List.of(
                new ComputerCategoryDefinition(), new CameraCategoryDefinition(), phone));
        Product product = phone.create(
                new ProductCommonData("Phone", "Test", 0, 1, 100), new Scanner(""));
        Collection<Product> products = new Collection<>();
        products.addCollectable(product);

        // == checks that the very same objects are returned.
        assertTrue(phone == registry.findByFilterOption(5).orElseThrow());
        assertTrue(product == FilteredProducts.byCategory(products, "PHONE")
                .getCollection().get(0));
        assertTrue(FilteredProducts.byCategory(products, "PC").getCollection().isEmpty());
    }

    // Returns fixed data and never reads the scanner.
    private static class StubDefinition implements ProductCategoryDefinition {
        private final String code;
        private final int filterOption;

        StubDefinition(String code, int filterOption) {
            this.code = code;
            this.filterOption = filterOption;
        }

        @Override
        public String code() {
            return code;
        }

        @Override
        public int filterOption() {
            return filterOption;
        }

        @Override
        public String filterLabel() {
            return code;
        }

        @Override
        public Product create(ProductCommonData data, Scanner scanner) {
            return new TestProduct(data, code);
        }
    }

    private static class TestProduct extends Product {
        private final String code;

        TestProduct(ProductCommonData data, String code) {
            super(data.label(), data.description(), data.discount(), data.quantity(), data.price());
            this.code = code;
        }

        @Override
        public String categoryCode() {
            return code;
        }

        @Override
        public String productCategory() {
            return code;
        }

        @Override
        protected List<String> categoryDetails() {
            return List.of();
        }
    }
}
