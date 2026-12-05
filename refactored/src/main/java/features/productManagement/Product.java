package features.productManagement;

import features.userRating.Rating;
import features.utilityClasses.Collection;

public abstract class Product {
    private static int productCounter = 0;
    private int productID;
    protected String productLabel;
    protected String productDesc; // a brief description of the product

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

    // getters and setters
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

    // Methods
    public abstract String productCategory();

    public abstract String categoryCode();

    public void productInfo() { // Polymorph method to redefine in subclasses
        System.out.println("Name : " + productLabel);
        System.out.println("Item description : " + productDesc);
        System.out.println("Quantity in stock : " + productQuantity);

        if (productDiscountPercent != 0) {
            System.out.println("Discount percentage : " + productDiscountPercent);
            System.out.println("Original price: " + productPrice);
            System.out.println("Price after reduction : " + (productPrice * (1 - productDiscountPercent / 100)));
        } else {
            System.out.println("Price : " + productPrice);
        }

    }

    public String toString() {
        productInfo();
        return "";
    }

}
