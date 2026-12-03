package edu.schoolcanteensystem.threads;

import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.services.InventoryManager;

import java.util.*;

public class LowStockMonitor extends Thread {

    private final InventoryManager inventoryManager;
    private final long checkInterval;

    private volatile boolean running = true;

    private final Set<String> notifiedProductIds = new HashSet<>();

    public LowStockMonitor(InventoryManager inventoryManager, long checkInterval) {
        if (inventoryManager == null) {
            throw new IllegalArgumentException("Inventory Manager cannot be null!");
        }
        if (checkInterval <= 0) {
            throw new IllegalArgumentException("Check interval must be greater than 0");
        }
        this.inventoryManager = inventoryManager; //getters for methods
        this.checkInterval = checkInterval;
    }
    @Override
    public void run() {
        while (running) {
            List<Product> lowStockProducts = inventoryManager.getLowStockProduct();
            Set<String> currentLowStockIds = new HashSet<>();

            for (Product product : lowStockProducts) {
                String productId = product.getProductId();

                currentLowStockIds.add(productId);

                if (!notifiedProductIds.contains(productId)) {
                    System.out.println("LOW STOCK ALERT!: " + product.getProductName() + "(Remaining stock is: " + product.getStockQuantity() + ")");
                    notifiedProductIds.add(productId);
                }
            }
            //Removing products that is above the threshold of minimum stock
            notifiedProductIds.retainAll(currentLowStockIds);

            try {
                Thread.sleep(checkInterval); //To save CPU resources while program is running
            } catch (InterruptedException e) {
                if (!running) {
                    break;
                }
            }
        }
    }
    public void stopMonitoring() { //Stops when program is
        running = false;
        interrupt();
    }
}
