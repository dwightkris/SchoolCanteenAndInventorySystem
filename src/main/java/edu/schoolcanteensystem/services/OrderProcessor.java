package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.models.Order;
import edu.schoolcanteensystem.models.OrderItem;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.storage.OrderItemRepository;
import edu.schoolcanteensystem.storage.OrderRepository;
import edu.schoolcanteensystem.storage.ProductRepository;

import java.time.LocalDateTime;
import java.util.*;

//Places and cancels orders.
public class OrderProcessor {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final InventoryManager inventoryManager;

    public OrderProcessor(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                          ProductRepository productRepository, InventoryManager inventoryManager) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.inventoryManager = inventoryManager;
    }

    //Creates the next order ID: ORD001, ORD002, ...
    public String getNextOrderId() {
        int max = 0;

        for (Order order : orderRepository.readOrderList()) {
            String id = order.getOrderId().toUpperCase();

            if (id.startsWith("ORD")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(3)));
                } catch (NumberFormatException e) {

                }
            }
        }
        return String.format("ORD%03d", max + 1);
    }

    //Places an order: checks the stock, deducts it, then saves the order and its items.
    public boolean placeOrder(String orderId, List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("The cart is empty.");
            return false;
        }

        //Step 1: make sure there is enough stock for every item
        for (OrderItem item : items) {
            Product product = productRepository.findProductById(item.getProductId());

            if (product == null || product.getStockQuantity() < item.getQuantity()) {
                System.out.println("Not enough stock for " + item.getProductName() + ".");
                return false;
            }
        }

        //Step 2: deduct the stock
        double total = 0;

        for (OrderItem item : items) {
            if (!inventoryManager.deductStock(item.getProductId(), item.getQuantity())) {
                System.out.println("Could not deduct stock for " + item.getProductName() + ".");
                return false;
            }
            total += item.getSubtotal();
        }

        //Step 3: save the order and its items
        Order order = new Order(orderId, LocalDateTime.now(), Math.round(total * 100.0) / 100.0);

        List<OrderItem> allItems = orderItemRepository.readOrderItems();
        allItems.addAll(items);

        return orderRepository.addOrder(order) && orderItemRepository.saveOrderItems(allItems);
    }

    //Cancels an order: puts the stock back, then removes the order and its items.
    public boolean cancelOrder(String orderId) {
        List<OrderItem> remaining = new ArrayList<>();

        for (OrderItem item : orderItemRepository.readOrderItems()) {
            if (item.getOrderId().equalsIgnoreCase(orderId)) {
                inventoryManager.restockProduct(item.getProductId(), item.getQuantity());
            } else {
                remaining.add(item);
            }
        }
        return orderItemRepository.saveOrderItems(remaining) && orderRepository.deleteOrder(orderId);
    }

    //Gets all items of one order
    public List<OrderItem> getItemsForOrder(String orderId) {
        List<OrderItem> result = new ArrayList<>();

        for (OrderItem item : orderItemRepository.readOrderItems()) {
            if (item.getOrderId().equalsIgnoreCase(orderId)) {
                result.add(item);
            }
        }
        return result;
    }
}