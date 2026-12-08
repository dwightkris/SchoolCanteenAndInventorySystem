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
        Map<String, Integer> needed = new LinkedHashMap<>(); //How many of each product the whole order needs
        double total = 0;

        //Step 1: rebuild every line from the files (names, options and prices can have changed)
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
                items.add(new OrderItem(orderId + "-" + (items.size() + 1), orderId, product.getProductId(), product.getProductName(),
                        variant == null ? null : variant.getVariantId(), variant == null ? null : variant.getVariantName(),
                        line.quantity(), price));
            } catch (IllegalArgumentException e) {
                System.out.println("Could not build the order: " + e.getMessage());
                return null;
            }

            needed.merge(product.getProductId(), line.quantity(), Integer::sum);
            total += price * line.quantity();
        }

        //Step 2: make sure there is enough stock for the WHOLE order (one product can be on several lines)
        for (Map.Entry<String, Integer> entry : needed.entrySet()) {
            Product product = productRepository.findProductById(entry.getKey());

            if (product.getStockQuantity() < entry.getValue()) {
                System.out.println("Sorry, only " + product.getStockQuantity() + " of " + product.getProductName() + " left.");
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
                restoreStock(deducted);
                return null;
            }
        }

        //Step 4: save the order and its items. If saving fails, put the stock back.
        Order order = new Order(orderId, LocalDateTime.now(), Math.round(total * 100.0) / 100.0);

        if (!orderRepository.addOrder(order)) {
            restoreStock(deducted);
            return null;
        }

        List<OrderItem> allItems = orderItemRepository.readOrderItems();
        allItems.addAll(items);

        if (!orderItemRepository.saveOrderItems(allItems)) {
            orderRepository.deleteOrder(orderId);
            restoreStock(deducted);
            return null;
        }
        return order;
    }

    //Cancels an order: puts the stock back, then removes the order and its items.
    public boolean cancelOrder(String orderId) {
        List<OrderItem> remaining = new ArrayList<>();
        Map<String, Integer> toRestore = new LinkedHashMap<>();

        for (OrderItem item : orderItemRepository.readOrderItems()) {
            if (item.getOrderId().equalsIgnoreCase(orderId)) {
                toRestore.merge(item.getProductId(), item.getQuantity(), Integer::sum);
            } else {
                remaining.add(item);
            }
        }

        if (!orderItemRepository.saveOrderItems(remaining) || !orderRepository.deleteOrder(orderId)) {
            return false;
        }
        restoreStock(toRestore);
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
    private void restoreStock(Map<String, Integer> quantities) {
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            if (productRepository.findProductById(entry.getKey()) == null) {
                System.out.println("Product " + entry.getKey() + " no longer exists. Its stock was not restored.");
            } else if (!inventoryManager.restockProduct(entry.getKey(), entry.getValue())) {
                System.out.println("Warning: could not restore the stock for " + entry.getKey());
            }
        }
    }
}
