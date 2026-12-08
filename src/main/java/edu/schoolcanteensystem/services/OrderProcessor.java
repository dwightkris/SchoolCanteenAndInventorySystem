package edu.schoolcanteensystem.services;

import edu.schoolcanteensystem.models.Order;
import edu.schoolcanteensystem.models.OrderItem;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.models.ProductVariant;
import edu.schoolcanteensystem.storage.OrderItemRepository;
import edu.schoolcanteensystem.storage.OrderRepository;
import edu.schoolcanteensystem.storage.ProductRepository;
import edu.schoolcanteensystem.storage.ProductVariantRepository;

import java.time.LocalDateTime;
import java.util.*;

public class OrderProcessor {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final InventoryManager inventoryManager;

    public OrderProcessor(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
                          ProductRepository productRepository, ProductVariantRepository variantRepository,
                          InventoryManager inventoryManager) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.inventoryManager = inventoryManager;
    }

    //Places an order from the cart.
    public Order placeOrder(List<CartService.CartLine> cart) {
        if (cart == null || cart.isEmpty()) {
            System.out.println("The cart is empty.");
            return null;
        }

        String orderId = getNextOrderId();
        List<OrderItem> items = new ArrayList<>();
        Map<String, Integer> needed = new LinkedHashMap<>();
        double total = 0;

        //Step 1: Rebuild every line using the latest data from the files.
        for (CartService.CartLine line : cart) {
            Product product = productRepository.findProductById(line.product().getProductId());

            if (product == null) {
                System.out.println("Sorry, " + line.product().getProductName() + " is no longer available.");
                return null;
            }

            ProductVariant variant = null;

            if (line.variant() != null) {
                variant = variantRepository.findProductVariantByVariantId(line.variant().getVariantId());

                if (variant == null || !variant.getProductId().equalsIgnoreCase(product.getProductId())) {
                    System.out.println("Sorry, that option of " + product.getProductName() + " is no longer available.");
                    return null;
                }
            }

            double price = variant != null ? variant.getPrice() : product.getPrice();

            try {
                items.add(new OrderItem(
                        orderId + "-" + (items.size() + 1),
                        orderId,
                        product.getProductId(),
                        product.getProductName(),
                        variant == null ? null : variant.getVariantId(),
                        variant == null ? null : variant.getVariantName(),
                        line.quantity(),
                        price
                ));
            } catch (IllegalArgumentException e) {
                System.out.println("Could not build the order: " + e.getMessage());
                return null;
            }

            needed.merge(product.getProductId(), line.quantity(), Integer::sum);
            total += price * line.quantity();
        }

        //Step 2: Check stock for the entire order.
        for (Map.Entry<String, Integer> entry : needed.entrySet()) {
            Product product = productRepository.findProductById(entry.getKey());

            if (product == null || product.getStockQuantity() < entry.getValue()) {
                System.out.println("Sorry, there is insufficient stock for product: " + entry.getKey());
                return null;
            }
        }

        //Step 3: Deduct stock.
        Map<String, Integer> deducted = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : needed.entrySet()) {
            if (inventoryManager.deductStock(entry.getKey(), entry.getValue())) {
                deducted.put(entry.getKey(), entry.getValue());
            } else {
                System.out.println("Could not deduct stock for " + entry.getKey() + ". The order was not placed.");

                if (!restoreStock(deducted)) {
                    System.out.println("WARNING: Stock rollback was incomplete. Check inventory records.");
                }

                return null;
            }
        }

        //Step 4: Save the order and its items.
        Order order = new Order(
                orderId,
                LocalDateTime.now(),
                Math.round(total * 100.0) / 100.0
        );

        if (!orderRepository.addOrder(order)) {
            if (!restoreStock(deducted)) {
                System.out.println("WARNING: Stock rollback was incomplete. Check inventory records.");
            }

            return null;
        }

        List<OrderItem> allItems = orderItemRepository.readOrderItems();
        allItems.addAll(items);

        if (!orderItemRepository.saveOrderItems(allItems)) {
            if (!orderRepository.deleteOrder(orderId)) {
                System.out.println("WARNING: The order record could not be removed.");
            }

            if (!restoreStock(deducted)) {
                System.out.println("WARNING: Stock rollback was incomplete. Check inventory records.");
            }

            return null;
        }

        return order;
    }

    //Cancels an order and restores its stock.
    public boolean cancelOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return false;
        }

        Order order = orderRepository.findOrderById(orderId);

        if (order == null) {
            System.out.println("Order not found: " + orderId);
            return false;
        }

        List<OrderItem> allItems = orderItemRepository.readOrderItems();
        List<OrderItem> remaining = new ArrayList<>();
        Map<String, Integer> toRestore = new LinkedHashMap<>();

        //Collect the items belonging to this order.
        for (OrderItem item : allItems) {
            if (item.getOrderId().equalsIgnoreCase(orderId)) {
                toRestore.merge(item.getProductId(), item.getQuantity(), Integer::sum);
            } else {
                remaining.add(item);
            }
        }

        if (toRestore.isEmpty()) {
            System.out.println("No order items were found. Cancellation stopped.");
            return false;
        }

        //Restore stock before deleting the order records.
        if (!restoreStock(toRestore)) {
            System.out.println("Cancellation stopped because stock could not be fully restored.");
            return false;
        }

        //Remove the order items.
        if (!orderItemRepository.saveOrderItems(remaining)) {
            if (!reverseStockRestoration(toRestore)) {
                System.out.println("WARNING: Stock rollback failed. Check inventory records.");
            }

            System.out.println("Could not remove order items. Cancellation failed.");
            return false;
        }

        //Remove the order itself.
        if (!orderRepository.deleteOrder(orderId)) {
            boolean itemsRestored = orderItemRepository.saveOrderItems(allItems);

            if (itemsRestored) {
                if (!reverseStockRestoration(toRestore)) {
                    System.out.println("WARNING: Stock rollback failed. Check inventory records.");
                }
            } else {
                System.out.println("WARNING: Original order items could not be restored.");
                System.out.println("Stock remains restored. Check the order and inventory records.");
            }

            System.out.println("Could not delete the order. Cancellation failed.");
            return false;
        }

        System.out.println("Order " + orderId + " was successfully cancelled.");
        return true;
    }

    //Gets all items belonging to one order.
    public List<OrderItem> getItemsForOrder(String orderId) {
        List<OrderItem> result = new ArrayList<>();

        for (OrderItem item : orderItemRepository.readOrderItems()) {
            if (item.getOrderId().equalsIgnoreCase(orderId)) {
                result.add(item);
            }
        }

        return result;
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
                    //Skip IDs that do not contain a valid number.
                }
            }
        }

        return String.format("ORD%03d", max + 1);
    }

    //Restores stock after a failed order operation or cancellation.
    private boolean restoreStock(Map<String, Integer> quantities) {
        Map<String, Integer> restored = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();

            if (!inventoryManager.restockProduct(productId, quantity)) {
                System.out.println("Could not restore stock for " + productId + ".");

                if (!reverseStockRestoration(restored)) {
                    System.out.println("WARNING: Some stock restorations could not be reversed.");
                }

                return false;
            }

            restored.put(productId, quantity);
        }

        return true;
    }

    //Reverses stock that was previously restored.
    private boolean reverseStockRestoration(Map<String, Integer> quantities) {
        boolean success = true;

        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            if (!inventoryManager.deductStock(entry.getKey(), entry.getValue())) {
                System.out.println("Could not reverse stock for " + entry.getKey() + ".");
                success = false;
            }
        }

        return success;
    }
}