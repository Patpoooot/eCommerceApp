package features.productManagement;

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

    public String categoryName() {
        return categoryCode();
    }

    public String productInfo() {
        String description = String.join(System.lineSeparator(),
                "Category: " + categoryName(),
                "Name : " + productLabel,
                "Item description : " + productDesc,
                "Quantity in stock : " + productQuantity);

        if (productDiscountPercent == 0) {
            return description + System.lineSeparator() + "Price : " + productPrice;
        }

        float reducedPrice = productPrice * (1 - productDiscountPercent / 100);
        return String.join(System.lineSeparator(),
                description,
                "Discount percentage : " + productDiscountPercent,
                "Original price: " + productPrice,
                "Price after reduction : " + reducedPrice);
    }

    @Override
    public String toString() {
        return productInfo();
    }

}
