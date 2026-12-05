package features.productManagement;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import features.userRating.Rating;
import features.utilityClasses.Collection;

public abstract class Product {
    private static int productCounter = 0;
    private int productID;
    protected String productLabel;
    protected String productDesc;

    protected float productDiscountPercent;
    protected int productQuantity;
    protected float productPrice;

    private final Collection<Rating> customersRatings;
    private float averageOfStars = 0;

    public void calculateAverageOfStars() {
        averageOfStars = 0;
        if (customersRatings.getCollection().isEmpty()) {
            return; // an unrated product shows 0 stars, not NaN
        }
        for (Rating rating : customersRatings.getCollection()) {
            averageOfStars += rating.getNumberOfStars();
        }
        averageOfStars = averageOfStars / customersRatings.getCollection().size();
    }

    public Product(String label, String desc, float discount, int quantity, float price) {
        productID = Product.productCounter;
        Product.productCounter++;
        productLabel = label;
        productDesc = desc;

        productDiscountPercent = discount;
        productQuantity = quantity;
        productPrice = price;

        customersRatings = new Collection<Rating>();

    }

    public String getProductLabel() {
        return productLabel;
    }

    public String getProductDesc() {
        return productDesc;
    }

    public float getProductDiscountPercent() {
        return productDiscountPercent;
    }

    public int getProductQuantity() {
        return productQuantity;
    }

    public float getProductPrice() {
        return productPrice;
    }

    public int getProductID() {
        return productID;
    }

    public Collection<Rating> getCustomerRatings() {
        return customersRatings;
    }

    public float getAverageOfStars() {
        return averageOfStars;
    }

    public void setProductLabel(String label) {
        productLabel = label;

    }

    public void setProductDesc(String desc) {

        productDesc = desc;

    }

    public void setProductDiscountPercent(float discount) {

        productDiscountPercent = discount;

    }

    public void setProductQuantity(int quan) {

        productQuantity = quan;

    }

    public void setProductPrice(float price) {

        productPrice = price;
    }

    public abstract String productCategory();

    public abstract String categoryCode();

    protected abstract List<String> categoryDetails();

    public List<String> details() {
        List<String> rows = new ArrayList<>();
        rows.add("Category: " + productCategory());
        rows.add("Description: " + productDesc);
        rows.addAll(categoryDetails());
        rows.add("In stock: " + productQuantity);
        rows.add(priceText());
        rows.add(ratingText());
        return rows;
    }

    // Locale.ROOT keeps the decimal point even on systems that use a comma.
    private String priceText() {
        if (productDiscountPercent == 0) {
            return String.format(Locale.ROOT, "Price: $%.2f", productPrice);
        }
        float discounted = productPrice * (1 - productDiscountPercent / 100);
        return String.format(Locale.ROOT, "Price: $%.2f (%d%% off $%.2f)", discounted,
                Math.round(productDiscountPercent), productPrice);
    }

    private String ratingText() {
        int count = customersRatings.getCollection().size();
        if (count == 0) {
            return "Rating: not rated yet";
        }
        return String.format(Locale.ROOT, "Rating: %.1f of 4 (%d %s)", averageOfStars, count,
                count == 1 ? "rating" : "ratings");
    }

    @Override
    public String toString() {
        return productLabel;
    }

}
