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

//Places and cancels orders. The order is built from the newest data in the files,
//so the prices and stock are checked again at the moment the customer checks out.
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

    //Places an order from the cart. Returns the saved Order, or null if nothing was saved.
    public Order placeOrder(List<CartService.CartLine> cart) {
        if (cart == null || cart.isEmpty()) {
            System.out.println("The cart is empty.");
            return null;
        }

        String orderId = getNextOrderId();
        List<OrderItem> items = new ArrayList<>();
        Map<String, Integer> needed = new LinkedHashMap<>();
        double total = 0;

        //Step 1: rebuild every line from the files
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
                items.add(new OrderItem(orderId + "-" + (items.size() + 1), orderId, product.getProductId(),
                        product.getProductName(),
                        variant == null ? null : variant.getVariantId(),
                        variant == null ? null : variant.getVariantName(),
                        line.quantity(), price));
            } catch (IllegalArgumentException e) {
                System.out.println("Could not build the order: " + e.getMessage());
                return null;
            }

            needed.merge(product.getProductId(), line.quantity(), Integer::sum);
            total += price * line.quantity();
        }

        //Step 2: make sure there is enough stock for the WHOLE order
        for (Map.Entry<String, Integer> entry : needed.entrySet()) {
            Product product = productRepository.findProductById(entry.getKey());

            if (product == null || product.getStockQuantity() < entry.getValue()) {
                System.out.println("Sorry, there is insufficient stock for product: " + entry.getKey());
                return null;
            }
        }

        //Step 3: deduct the stock. If one product fails, put back what was already deducted.
        Map<String, Integer> deducted = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : needed.entrySet()) {
            if (inventoryManager.deductStock(entry.getKey(), entry.getValue())) {
                deducted.put(entry.getKey(), entry.getValue());
            } else {
                System.out.println("Could not deduct the stock for " + entry.getKey() + ". The order was not placed.");

                if (!restoreStock(deducted)) {
                    System.out.println("WARNING: Stock rollback was incomplete.");
                }

                return null;
            }
        }

        //Step 4: save the order and its items. If saving fails, put the stock back.
        Order order = new Order(orderId, LocalDateTime.now(), Math.round(total * 100.0) / 100.0);

        if (!orderRepository.addOrder(order)) {
            if (!restoreStock(deducted)) {
                System.out.println("WARNING: Stock rollback was incomplete.");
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
                System.out.println("WARNING: Stock rollback was incomplete.");
            }

            return null;
        }

        return order;
    }

    //Cancels an order: restores stock, then removes the order and its items.
    public boolean cancelOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return false;
        }

        if (orderRepository.findOrderById(orderId) == null) {
            System.out.println("Order not found: " + orderId);
            return false;
        }

        List<OrderItem> allItems = orderItemRepository.readOrderItems();
        List<OrderItem> remaining = new ArrayList<>();
        Map<String, Integer> toRestore = new LinkedHashMap<>();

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

        //Restore stock before modifying order records.
        if (!restoreStock(toRestore)) {
            System.out.println("Cancellation stopped because stock could not be fully restored.");
            return false;
        }

        //Remove the order's items.
        if (!orderItemRepository.saveOrderItems(remaining)) {
            reverseStockRestoration(toRestore);
            System.out.println("Could not remove order items. Cancellation failed.");
            return false;
        }

        //Remove the order itself.
        if (!orderRepository.deleteOrder(orderId)) {
            boolean itemsRestored = orderItemRepository.saveOrderItems(allItems);
            boolean stockReversed = reverseStockRestoration(toRestore);

            if (!itemsRestored) {
                System.out.println("Warning: Could not restore the original order items.");
            }

            if (!stockReversed) {
                System.out.println("Warning: Could not reverse the stock restoration.");
            }

            return false;
        }

        System.out.println("Order " + orderId + " was successfully cancelled.");
        return true;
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

    //Creates the next order ID: ORD001, ORD002, ...
    public String getNextOrderId() {
        int max = 0;

        for (Order order : orderRepository.readOrderList()) {
            String id = order.getOrderId().toUpperCase();

            if (id.startsWith("ORD")) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(3)));
                } catch (NumberFormatException e) {
                    //Not a number after "ORD", so skip this ID
                }
            }
        }

        return String.format("ORD%03d", max + 1);
    }

    //Puts stock back (used when an order is cancelled or fails halfway)
    private boolean restoreStock(Map<String, Integer> quantities) {
        Map<String, Integer> restored = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            String productId = entry.getKey();
            int quantity = entry.getValue();

            if (!inventoryManager.restockProduct(productId, quantity)) {
                System.out.println("Could not restore stock for " + productId + ".");

                if (!reverseStockRestoration(restored)) {
                    System.out.println("Warning: Some restored stock could not be reversed.");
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