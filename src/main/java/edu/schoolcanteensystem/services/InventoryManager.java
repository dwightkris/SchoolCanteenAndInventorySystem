package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.models.InventoryLog;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.storage.InventoryLogRepository;
import edu.schoolcanteensystem.storage.ProductRepository;

import java.time.LocalDateTime;
import java.util.*;

public class InventoryManager {

    private final ProductRepository productRepository;
    private final InventoryLogRepository inventoryLogRepository;

    public InventoryManager(ProductRepository productRepository, InventoryLogRepository inventoryLogRepository) {
        this.productRepository = productRepository;
        this.inventoryLogRepository = inventoryLogRepository;
    }

    //Generates ordered inventory log IDs.
    private String generateLogId() {
        List<InventoryLog> logs = inventoryLogRepository.readInventoryLogs();

        int highestId = 0;

        for (InventoryLog log : logs) {
            String id = log.getLogId();

            if (id != null && id.matches("LOG\\d+")) {
                try {
                    int number = Integer.parseInt(id.substring(3));
                    highestId = Math.max(highestId, number);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid inventory log ID: " + id);
                }
            }
        }

        return String.format("LOG%03d", highestId + 1);
    }

    //Restocks a product.
    public boolean restockProduct(String productId, int quantity) {
        if (quantity <= 0) {
            System.out.println("Restock quantity must be greater than zero!");
            return false;
        }

        Product product = productRepository.findProductById(productId);

        if (product == null) {
            System.out.println("Product is not found: " + productId);
            return false;
        }

        int previousStock = product.getStockQuantity();

        if (quantity > Integer.MAX_VALUE - previousStock) {
            System.out.println("Stock quantity exceeds the maximum allowed value!");
            return false;
        }

        int newStock = previousStock + quantity;

        product.setStockQuantity(newStock);

        if (!productRepository.updateProduct(product)) {
            return false;
        }

        InventoryLog log = new InventoryLog(
                generateLogId(),
                product.getProductId(),
                "RESTOCK",
                quantity,
                previousStock,
                newStock,
                LocalDateTime.now()
        );

        if (!inventoryLogRepository.addLog(log)) {
            rollbackStock(product, previousStock);
            return false;
        }

        return true;
    }

    //Deducts stock from a product.
    public boolean deductStock(String productId, int quantity) {
        if (quantity <= 0) {
            System.out.println("Deduction quantity must be greater than zero!");
            return false;
        }

        Product product = productRepository.findProductById(productId);

        if (product == null) {
            System.out.println("Product not found: " + productId);
            return false;
        }

        int previousStock = product.getStockQuantity();

        if (quantity > previousStock) {
            System.out.println("Insufficient stock!");
            return false;
        }

        int newStock = previousStock - quantity;

        product.setStockQuantity(newStock);

        if (!productRepository.updateProduct(product)) {
            return false;
        }

        InventoryLog log = new InventoryLog(
                generateLogId(),
                product.getProductId(),
                "SALE",
                -quantity,
                previousStock,
                newStock,
                LocalDateTime.now()
        );

        if (!inventoryLogRepository.addLog(log)) {
            rollbackStock(product, previousStock);
            return false;
        }

        return true;
    }

    //Adjusts a product's stock to a specified quantity.
    public boolean adjustStock(String productId, int adjustedStock) {
        if (adjustedStock < 0) {
            System.out.println("Adjusted stock cannot be negative!");
            return false;
        }

        Product product = productRepository.findProductById(productId);

        if (product == null) {
            System.out.println("Product not found: " + productId);
            return false;
        }

        int previousStock = product.getStockQuantity();

        int quantityChanged = adjustedStock - previousStock;

        if (quantityChanged == 0) {
            System.out.println("Stock is already at the specified quantity.");
            return false;
        }

        product.setStockQuantity(adjustedStock);

        if (!productRepository.updateProduct(product)) {
            return false;
        }

        InventoryLog log = new InventoryLog(
                generateLogId(),
                product.getProductId(),
                "ADJUSTMENT",
                quantityChanged,
                previousStock,
                adjustedStock,
                LocalDateTime.now()
        );

        if (!inventoryLogRepository.addLog(log)) {
            rollbackStock(product, previousStock);
            return false;
        }

        return true;
    }

    //Restores the previous stock if saving the inventory log fails.
    private boolean rollbackStock(Product product, int previousStock) {
        product.setStockQuantity(previousStock);

        if (!productRepository.updateProduct(product)) {
            System.out.println("WARNING: Stock rollback failed for product "
                    + product.getProductId() + ". Check the inventory file.");
            return false;
        }

        System.out.println("Stock change was successfully undone.");
        return true;
    }

    //Retrieves products at or below their minimum stock level.
    public List<Product> getLowStockProduct() {
        List<Product> lowStockProduct = new ArrayList<>();

        for (Product product : productRepository.readProductsList()) {
            if (product.getStockQuantity() <= product.getMinimumStock()) {
                lowStockProduct.add(product);
            }
        }

        return lowStockProduct;
    }
}