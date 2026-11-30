package edu.schoolcanteensystem.models;

public class ProductVariant {

    //private field
    private String variantId;
    private String productId;
    private String variantName;
    private double price;

    //Constructors
    public ProductVariant(String variantId, String productId, String variantName, double price) {
        this.variantId = variantId;
        this.productId = productId;
        this.variantName = variantName;
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.price = price;
    }

    //Getters and Setters
    public String getVariantId() {
        return variantId;
    }

    public String getProductId() {
        return productId;
    }

    public String getVariantName() {
        return variantName;
    }
    public double getPrice() {
        return price;
    }

    public void setVariantName(String variantName) {
        this.variantName = variantName;
    }
    public void setPrice (double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Invalid Price. Price cannot be negative");
        }
        this.price = price;
    }

}
