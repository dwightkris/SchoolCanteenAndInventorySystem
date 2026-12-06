package edu.schoolcanteensystem.storage;

import edu.schoolcanteensystem.models.InventoryLog;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class InventoryLogRepository {

    //This class will focus on editing the inventory_logs.csv and lets the administrators and staffs do CRUD operations.
    private final Path filePath;

    public InventoryLogRepository(Path filePath) {
        this.filePath = filePath;
    }

    //Loads all items from inventory_logs.csv
    public List<InventoryLog> readInventoryLogs() {
        List<InventoryLog> logs = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return logs;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);
                if (data.length != 7) {
                    System.out.println("Invalid inventory log row: " + line);
                    continue;
                }

                try {
                    InventoryLog log = new InventoryLog(data[0].trim(), data[1].trim(), data[2].trim(),
                            Integer.parseInt(data[3].trim()), Integer.parseInt(data[4].trim()),
                            Integer.parseInt(data[5].trim()), LocalDateTime.parse(data[6].trim()));
                    logs.add(log);
                } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
                    System.out.println("Invalid inventory log data in row: " + line + " - " + e.getMessage());
                }

            }
        } catch (IOException e) {
            System.out.println("Error loading inventory logs: " + e.getMessage());
        }
        return logs;
    }

    //Finds inventory log using its ID
    public InventoryLog findById(String logId) {
        if (logId == null || logId.isBlank()) {
            System.out.println("Log ID cannot be null or blank.");
            return null;
        }
        for (InventoryLog log : readInventoryLogs()) {
            if (log.getLogId().equalsIgnoreCase(logId)) {
                return log;
            }
        }
        return null;
    }

    //Adds new inventory log
    public boolean addLog(InventoryLog log) {
        if (log == null) {
            System.out.println("Inventory log cannot be null!");
            return false;
        }
        List<InventoryLog> logs = readInventoryLogs();
        for (InventoryLog existingLog : logs) {
            if (existingLog.getLogId().equalsIgnoreCase(log.getLogId())) {
                System.out.println("Error: Log ID already exists!");
                return false;
            }
        }
        logs.add(log);

        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write("logId,productId,changeType,quantityChanged,previousStock,newStock,logDate");
            writer.newLine();

            for (InventoryLog existingLog : logs) {
                writer.write(existingLog.getLogId() + "," + existingLog.getProductId() + "," + existingLog.getChangeType() + "," + existingLog.getQuantityChanged() + "," + existingLog.getPreviousStock() + "," + existingLog.getNewStock() + "," + existingLog.getLogDate());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error adding inventory log: " + e.getMessage());
            return false;
        }
    }
}
