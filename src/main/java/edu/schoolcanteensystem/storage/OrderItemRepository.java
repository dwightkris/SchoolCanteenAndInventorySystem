package edu.schoolcanteensystem.storage;

import edu.schoolcanteensystem.models.OrderItem;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

//This class focuses on editing the orderItems.csv and lets the administrators and staffs have CRUD operations.
public class OrderItemRepository {

    private static final Path filePath = Path.of("data", "order_items.csv");

    //Loads all items from orderItems.csv
    public List<OrderItem> readOrderItems() {
        List<OrderItem> items = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return items;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 8) {
                    System.out.println("Invalid Order item row" + line);
                    continue;
                }
                try {
                    String orderItemId = data[0].trim();
                    String orderId = data[1].trim();
                    String productId = data[2].trim();
                    String productName = data[3].trim();
                    String variantId = data[4].trim().isEmpty() ? null : data[4].trim();
                    String variantName = data[5].trim().isEmpty() ? null : data[5].trim();
                    int quantity = Integer.parseInt(data[6].trim());
                    double unitPrice = Double.parseDouble(data[7].trim());

                    OrderItem orderItem = new OrderItem(orderItemId, orderId, productId, productName, variantId, variantName, quantity, unitPrice);
                    items.add(orderItem);

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid data in row: " + line + " - " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading OrderItemRepository.csv file: " + e.getMessage());
        }
        return items;
    }

    //Saves all order items into order_items.csv
    public boolean saveOrderItems(List<OrderItem> items) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write("orderItemId,orderId,productId,productName,variantId,variantName,quantity,unitPrice");
            writer.newLine();

            for (OrderItem item : items) {
                writer.write(item.getOrderItemId() + "," + item.getOrderId() + "," + item.getProductId() + "," + item.getProductName() + "," + (item.getVariantId() == null ? " " : item.getVariantId()) + "," + (item.getVariantName() == null ? " " : item.getVariantName()) + "," + item.getQuantity() + "," + item.getUnitPrice());
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error saving in order_items.csv: " + e.getMessage());
        }
        return false;
    }

    //Finds order items by its ID
    public OrderItem findOrderItemsById(String orderItemId) {

        if (orderItemId == null || orderItemId.isBlank()) {
            return null;
        }
        List<OrderItem> items = readOrderItems();

        //Loops through the list
        for (OrderItem item : items) {
            if (item.getOrderItemId().equalsIgnoreCase(orderItemId)) {
                return item;
            }
        }
        return null;
    }

    //Adds new order item
    public boolean addOrderItem(OrderItem orderItem) {
        if (orderItem == null) {
            return false;
        }
        List<OrderItem> items = readOrderItems();
        for (OrderItem item : items) {
            if (item.getOrderItemId().equalsIgnoreCase(orderItem.getOrderItemId())) {
                System.out.println("Order item already exists.");
                return false;
            }
        }
        items.add(orderItem);
        return saveOrderItems(items);
    }

    //Updates an existing order item
    public boolean updateOrderItem(OrderItem updatedOrderItem) {
        if (updatedOrderItem == null) {
            return false;
        }
        List<OrderItem> items = readOrderItems();

        for (OrderItem item : items) {
            if (item.getOrderItemId().equalsIgnoreCase(updatedOrderItem.getOrderItemId())) {
                try {
                    item.setQuantity(updatedOrderItem.getQuantity());
                    item.setUnitPrice(updatedOrderItem.getUnitPrice());
                    return saveOrderItems(items);
                } catch (IllegalArgumentException e) {
                    System.out.println("Error updating file: " + e.getMessage());
                    return false;
                }
            }
        }
        System.out.println("Order Item not found!");
        return false;
    }

    //Deletes an order item by its ID
    public boolean deleteOrderItem(String orderItemId) {
        if (orderItemId == null || orderItemId.isBlank()) {
            return false;
        }
        List<OrderItem> items = readOrderItems();
        Iterator<OrderItem> iterator = items.iterator();

        while (iterator.hasNext()) {
            OrderItem item = iterator.next();

            if (item.getOrderItemId().equalsIgnoreCase(orderItemId)) {
                iterator.remove();
                return saveOrderItems(items);
            }
        }
        System.out.println("Order item not found.");
        return false;
    }
}

