package edu.schoolcanteensystem.storage;

import edu.schoolcanteensystem.models.Order;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;

//This class focuses on editing the order.csv and lets the administrators and staffs have CRUD operations.
public class OrderRepository {

    private static final Path filePath = Path.of("data", "order.csv");

    public List<Order> readOrderList() {
        List<Order> orders = new ArrayList<>();

        if (!Files.exists(filePath)) {
            return orders;
        }
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] data = line.split(",");

                if (data.length != 3) {
                    System.out.println("Invalid order row" + line); //Checks for empty rows.
                    continue;
                }
                try {
                    String orderId = data[0].trim();
                    LocalDateTime orderDate = LocalDateTime.parse(data[1].trim());
                    double totalAmount = Double.parseDouble(data[2].trim()); //Properly reads a row of raw text data, and saves it as a new Order Object.

                    Order order = new Order(orderId, orderDate, totalAmount);
                    orders.add(order);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid order row: " + line);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid order data in row: " + line + "\n" + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading order.csv: " + e.getMessage());
        }
        return orders;
    }

    //Finds an order by Order ID
    public Order findOrderById(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return null;
        }
        List<Order> orders = readOrderList();
        for (Order order : orders) {
            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }

    //Adds a new order and permanently adds it to order.csv
    public boolean addOrder(Order newOrder) {
        if (newOrder == null) {
            return false;
        }
        List<Order> orders = readOrderList();

        for (Order order : orders) {
            if (order.getOrderId().equalsIgnoreCase(newOrder.getOrderId())) { //Checks for duplicate orders
                System.out.println("Error: Order ID: " + newOrder.getOrderId() + " already exists!");
                return false;
            }
        }
        orders.add(newOrder);
        saveOrders(orders);
        return true;
    }

    //Saves orders in order.csv
    public boolean saveOrders(List<Order> orders) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            //Writes the CSV header
            writer.write("orderId,orderDate,totalAmount");
            writer.newLine();
            for (Order order : orders) {
                String line = String.format("%s,%s,%.2f", order.getOrderId(), order.getOrderDate(), order.getTotalAmount()); //Formats the headers properly.
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving orders.csv: " + e.getMessage());
            return false;
        }
        return true;
    }
    //Updates orders
    public boolean updateOrder(String orderId, double newTotalAmount) {
        if (orderId == null || orderId.isBlank() || newTotalAmount < 0) {
            return false;
        }
        List<Order> orders = readOrderList();
        for (Order order : orders) {
            if (order.getOrderId().equalsIgnoreCase(orderId)) {
                order.setTotalAmount(newTotalAmount);

                saveOrders(orders);
                return true;

            }
        }
        System.out.println("Error: Order ID: " + orderId + "does not exist!");
        return false;
    }
    //Deletes orders
    public boolean deleteOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return false;
        }
        List<Order> orders = readOrderList();

        Iterator<Order> iterator = orders.iterator();

        while (iterator.hasNext()) {
            Order order = iterator.next();

            if (order.getOrderId().equalsIgnoreCase(orderId)) {
                iterator.remove();

                saveOrders(orders);
                return true;
            }
        }
        System.out.println("Error: Order ID: " + orderId + "does not exist!");
        return false;
    }
}
