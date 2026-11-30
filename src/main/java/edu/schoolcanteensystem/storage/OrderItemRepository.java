package edu.schoolcanteensystem.storage;

import edu.schoolcanteensystem.models.Order;
import edu.schoolcanteensystem.models.OrderItem;
import edu.schoolcanteensystem.models.Product;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;

//This class focuses on editing the orderItems.csv and lets the administrators and staffs have CRUD operations.
public class OrderItemRepository {

    private static final Path filePath = Path.of("orderItems.csv");

    //Loads all items from orderItems.csv
    public List<OrderItem> readOrderItems() {
        List<OrderItem> items = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return items;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
        }
    }
}
