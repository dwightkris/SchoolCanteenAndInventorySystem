package edu.schoolcanteensystem.models;

public class OrderItem {

    //Initializing fields
    private final String orderItemId;
    private final String orderId;
    private final String productId;
    private final String productName;
    private final String variantId;
    private final String variantName;
    private int quantity;
    private double unitPrice;

    //Constructors
    public OrderItem(String orderItemId, String orderId, String productId, String productName, String variantId, String variantName, int quantity, double price) {
        if (orderItemId == null || orderItemId.isBlank()) {
            throw new IllegalArgumentException("Order Item ID cannot be null or blank");
        }
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("Order ID cannot be null or blank");
        }
        if ((variantId == null) != (variantName == null)) {
            throw new IllegalArgumentException("Variant ID and Variant Name must both be provided or both be null");
        }
        if (variantName != null && variantName.isBlank()) {
            throw new IllegalArgumentException("Variant Name cannot be blank");
        }
        if (productId == null || productId.isBlank()) {
            throw new IllegalArgumentException("Product ID cannot be null or blank");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Product Name cannot be null or blank");
        }
        if (variantId != null && variantId.isBlank()) {
            throw new IllegalArgumentException("Variant ID cannot be null or blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.orderItemId = orderItemId;
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.variantName = variantName;
        this.variantId = variantId;
        this.quantity = quantity;
        this.unitPrice = price;
    }
    //Getters
    public String getOrderItemId() {
        return orderItemId;
    }
    public String getOrderId() {
        return orderId;
    }
    public String getProductId() {
        return productId;
    }
    public String getProductName() {
        return productName;
    }
    public String getVariantName() {
        return variantName;
    }
    public String getVariantId() {
        return variantId;
    }
    public int getQuantity() {
        return quantity;
    }
    public double getUnitPrice() {
        return unitPrice;
    }
    //Method for getting subtotal
    public double getSubtotal() {
        return quantity * unitPrice;
    }

    //Setters
    public void setQuantity(int  quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }
        this.quantity = quantity;
    }
    public void setUnitPrice(double unitPrice) {
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.unitPrice = unitPrice;
    }
}
