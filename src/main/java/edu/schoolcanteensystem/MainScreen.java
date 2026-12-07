package edu.schoolcanteensystem;

import edu.schoolcanteensystem.services.InventoryManager;
import edu.schoolcanteensystem.storage.InventoryLogRepository;
import edu.schoolcanteensystem.storage.ProductRepository;
import edu.schoolcanteensystem.threads.LowStockMonitor;
import edu.schoolcanteensystem.ui.MainMenu;

import java.nio.file.Path;

public class MainScreen {
    static void main() {
        InventoryManager inventoryManager = new InventoryManager(
                new ProductRepository(),
                new InventoryLogRepository(Path.of("data", "inventory_logs.csv")));

        //Background thread that warns when a product runs low (checks every 10 seconds)
        LowStockMonitor lowStockMonitor = new LowStockMonitor(inventoryManager, 10_000);
        lowStockMonitor.start();

        MainMenu.displayMenu();

        lowStockMonitor.stopMonitoring(); //To save memory
    }
}