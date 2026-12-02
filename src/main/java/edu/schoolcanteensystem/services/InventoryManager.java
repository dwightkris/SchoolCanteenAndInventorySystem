package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.*;
import edu.schoolcanteensystem.models.InventoryLog;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.storage.InventoryLogRepository;
import edu.schoolcanteensystem.storage.ProductRepository;

import java.time.LocalDateTime;
import java.util.*;

public class InventoryManager {

    //Repository dependencies (to update the necessary stocks and transactions.
    private final ProductRepository productRepository;
    private final InventoryLogRepository inventoryLogRepository;

    //Constructors
    public InventoryManager(ProductRepository productRepository, InventoryLogRepository inventoryLogRepository) {
        this.productRepository = productRepository;
        this.inventoryLogRepository = inventoryLogRepository;
    }
    //Generates ordered inv log IDs
    private String generateLogId() {
        List<InventoryLog> logs = inventoryLogRepository.readInventoryLogs();

        int highestId = 0;

        for (InventoryLog log : logs) {
            String id = log.getLogId();

            if (id != null && id.matches("LOG\\D+")) {
                try {
                    int number = Integer.parseInt(id.substring(3));
                    highestId = Math.max(highestId, number);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid inventory log ID: " + id);
                }
            }
        }
        return String.format("LOG%03d",highestId + 1);
    }
    //Restocking Product Method!!!!!!!
    public boolean restockProduct(String productId, int quantity) {
        //Validating quantity
        if (quantity <= 0) {
            System.out.println("Restock quantity must be greater than zero!");
            return false;
        }

        //finding product
        Product product = productRepository.findProductById(productId);
        if (product == null) {
            System.out.println("Product is not found: " + productId);
            return false;
        }
        //Calculating stock changes within inventory
        int previousStock = product.getStockQuantity();
        if (quantity > Integer.MAX_VALUE - previousStock) {
            System.out.println("Stock quantity exceed the max allowed value!");
            return false;
        }
        int newStock = previousStock + quantity; //Calculation to add prev stock to new
        //Updating product stock
        product.setStockQuantity(newStock);
        if (!productRepository.updateProduct(product)) {
            return false;
        }
        //Create inventory log
        InventoryLog log = new InventoryLog(generateLogId(),productId,"RESTOCK",quantity,previousStock,newStock,LocalDateTime.now());
        //Saving inventory log
        if (!inventoryLogRepository.addLog(log)) {
            System.out.println("Warning: Stock has been updated, but inventory log could not be saved!");
            return false;
        }
        return true;
    }
}
