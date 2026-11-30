package edu.schoolcanteensystem.models;

public class Product {
    //Initializing fields
    private String productId;
    private String productName;
    private String category;
    private double price;
    private int stockQuantity;
    private int minimumStock;

    //Constructors
    public Product (String productId, String productName, String category, double price, int stockQuantity, int minimumStock) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.minimumStock = minimumStock;

    }

    //Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }


    //Handling negative integers for minimum stock and stock quantity
    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        this.stockQuantity = stockQuantity;
    }
    public int getMinimumStock() {
        return minimumStock;
    }

    public void setMinimumStock(int minimumStock) {
        if (minimumStock < 0) {
            throw new IllegalArgumentException("Minimum stock cannot be negative");
        }
        this.minimumStock = minimumStock;
    }
    public int getStockQuantity() {
        return stockQuantity;
    }


}

