package edu.schoolcanteensystem.models;

import java.time.LocalDateTime;

public class InventoryLog {
    //Initializing fields
    private final String logId;
    private final String productId;
    private final String changeType;
    private final int quantityChanged;
    private final int previousStock;
    private final int newStock;
    private final LocalDateTime logDate;

    //Constructor
    public InventoryLog(String logId,String productId,String changeType,int quantityChanged,int previousStock,int newStock, LocalDateTime logDate) {
        this.logId = logId;
        this.productId = productId;
        this.changeType = changeType;
        this.quantityChanged = quantityChanged;
        this.previousStock = previousStock;
        this.newStock = newStock;
        this.logDate = logDate;
    }
    //Getters
    public String getLogId() {
        return logId;
    }
    public String getProductId() {
        return productId;
    }
    public String getChangeType() {
        return changeType;
    }
    public int getQuantityChanged(){
        return quantityChanged;
    }
    public int getPreviousStock() {
        return previousStock;
    }
    public int getNewStock() {
        return newStock;
    }
    public LocalDateTime getLogDate() {
        return logDate;
    }

}
