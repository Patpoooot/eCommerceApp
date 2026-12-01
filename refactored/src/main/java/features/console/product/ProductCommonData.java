package features.console.product;

public record ProductCommonData(
        String label,
        String description,
        float discount,
        int quantity,
        float price) {
}
