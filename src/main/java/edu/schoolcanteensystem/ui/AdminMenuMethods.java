package edu.schoolcanteensystem.ui;

import edu.schoolcanteensystem.models.InventoryLog;
import edu.schoolcanteensystem.models.Order;
import edu.schoolcanteensystem.models.OrderItem;
import edu.schoolcanteensystem.services.OrderProcessor;
import edu.schoolcanteensystem.services.OrderService;
import edu.schoolcanteensystem.services.ReportService;
import edu.schoolcanteensystem.storage.OrderItemRepository;
import edu.schoolcanteensystem.storage.OrderRepository;
import edu.schoolcanteensystem.models.ProductVariant;
import edu.schoolcanteensystem.services.ProductVariantService;
import edu.schoolcanteensystem.storage.ProductRepository;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.services.ProductService;
import edu.schoolcanteensystem.storage.ProductVariantRepository;
import edu.schoolcanteensystem.services.InventoryManager;
import edu.schoolcanteensystem.storage.InventoryLogRepository;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class AdminMenuMethods {

    //Initializing dependencies.
    private static final ProductRepository productRepository = new ProductRepository();
    private static final ProductService productService = new ProductService(productRepository);

    private static final ProductVariantRepository variantRepository = new ProductVariantRepository();
    private static final ProductVariantService variantService = new ProductVariantService(variantRepository);

    private static final InventoryLogRepository inventoryLogRepository = new InventoryLogRepository(Path.of("data", "inventory_logs.csv"));
    private static final InventoryManager inventoryManager = new InventoryManager(productRepository, inventoryLogRepository);

    private static final OrderRepository orderRepository = new OrderRepository();
    private static final OrderItemRepository orderItemRepository = new OrderItemRepository();
    private static final OrderService orderService = new OrderService(orderRepository);
    private static final OrderProcessor orderProcessor = new OrderProcessor(orderRepository, orderItemRepository, productRepository, inventoryManager);
    private static final ReportService reportService = new ReportService(orderRepository, orderItemRepository, productRepository);

    private static final DateTimeFormatter orderDateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd hh:mm a");


    //ProductManagementMenu
    public static void productManagementMenu(Scanner input) {
        boolean running = true;

        while (running) {
            System.out.println("\n================================");
            System.out.println("       PRODUCT MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] View Products");
            System.out.println("[2] Search Products");
            System.out.println("[3] Add Products");
            System.out.println("[4] Update Product Information");
            System.out.println("[5] Delete Product");
            System.out.println("[0] Back to Main Menu");
            System.out.println("================================");

            System.out.println("Enter choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1": {
                    viewAllProducts();
                    break;
                }
                case "2": {
                    searchProducts(input);
                    break;
                }
                case "3": {
                    addProduct(input);
                    break;
                }
                case "4": {
                    updateProduct(input);
                    break;
                }
                case "5": {
                    deleteProduct(input);
                    break;
                }
                case "0": {
                    running = false;
                    break;
                }
                default: {
                    System.out.println("Invalid choice. Please try again.");
                    break;
                }
            }
        }
    }

    //Method that requires reading text input
    private static String readRequired(Scanner input, String prompt) {
        while (true) {
            System.out.println(prompt);
            String value = input.nextLine().trim();

            if (value.isEmpty()) {
                System.out.println("This field cannot be empty!");
            } else if (value.contains(",")) {
                System.out.println("Commas are not allowed!");
            } else {
                return value;
            }
        }
    }

    private static double readDouble(Scanner input, String prompt) {
        while (true) {
            System.out.println(prompt);
            String value = input.nextLine().trim();
            try {

                double number = Double.parseDouble(value);

                if (!Double.isFinite(number) || number < 0) {
                    System.out.println("Please enter a valid, non-negative number!");
                } else {
                    return number;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static int readInt(Scanner input, String prompt) {
        while (true) {
            System.out.println(prompt);
            String value = input.nextLine().trim();

            try {
                int number = Integer.parseInt(value);

                if (number < 0) {
                    System.out.println("Please enter a non-negative number!");
                } else {
                    return number;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static int readPositiveInt(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();

            try {
                int number = Integer.parseInt(value);

                if (number <= 0) {
                    System.out.println("Please enter a number greater than zero!");
                } else {
                    return number;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    // Display an individual product
    private static void displayProduct(Product product) {

        System.out.println("----------------------------------------");
        System.out.println("Product ID     : " + product.getProductId());
        System.out.println("Product Name   : " + product.getProductName());
        System.out.println("Category       : " + product.getCategory());
        System.out.printf("Price          : PHP %.2f%n", product.getPrice());
        System.out.println("Stock Quantity : " + product.getStockQuantity());
        System.out.println("Minimum Stock  : " + product.getMinimumStock());
        System.out.println("----------------------------------------");
    }


    //View all products method
    private static void viewAllProducts() {
        List<Product> products = productService.getAllProducts();

        if (products.isEmpty()) {
            System.out.println("\nNo products found.");
            return;
        }

        System.out.println("\n============================== PRODUCT LIST =============================================");
        System.out.printf("%-10s %-20s %-15s %-12s %-10s %-12s%n", "ID", "Name", "Category", "Price", "Stock", "Minimum");
        System.out.println("--------------------------------------------------------------------------------------------");

        for (Product product : products) {
            System.out.printf("%-10s %-20s %-15s PHP %-8.2f %-10d %-12d%n",
                    product.getProductId(),
                    product.getProductName(),
                    product.getCategory(),
                    product.getPrice(),
                    product.getStockQuantity(),
                    product.getMinimumStock());
        }
    }

    private static void searchProducts(Scanner input) {

        //Asks user to enter a product name
        System.out.println("Please enter a product name: ");
        String keyword = input.nextLine().trim();

        List<Product> result = productService.searchProducts(keyword);

        if (result.isEmpty()) {
            System.out.println("No matching product found!");
            return;
        }
        System.out.println("\nSearch Results");

        for (Product product : result) {
            displayProduct(product);
        }
    }

    //Adding product
    private static void addProduct(Scanner input) {
        System.out.println("\n========== Adding a Product ==========");

        String productId = readRequired(input, "Enter Product ID: ");
        String productName = readRequired(input, "Enter Product Name: ");
        String category = readRequired(input, "Enter Category: ");
        double unitPrice = readDouble(input, "How much will this sell for?: ");
        int stockQuantity = readInt(input, "Enter stock quantity: ");
        int minimumQuantity = readInt(input, "Enter minimum quantity: ");

        try {
            Product product = new Product(productId, productName, category, unitPrice, stockQuantity, minimumQuantity);

            if (productService.addProduct(product)) {
                System.out.println("\nProduct " + productName + " successfully added!");
            } else {
                System.out.println("\nFailed to add product.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error adding product: " + e.getMessage());
        }
    }

    //Update product
    private static void updateProduct(Scanner input) {
        System.out.println("============ Updating a Product =============");

        System.out.println("Please enter a Product ID: ");
        String productId = input.nextLine().trim();

        Product product = productService.getProductById(productId);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.println("\nCurrent Product information:");
        displayProduct(product);

        System.out.println("\nEnter the new information: ");
        System.out.println("Leave a field blank to keep its current value.");

        System.out.println("Enter the new Product Name: ");
        String newName = input.nextLine().trim();

        System.out.println("Enter the new Category: ");
        String category = input.nextLine().trim();

        System.out.println("Enter the new price: ");
        String unitPrice = input.nextLine().trim();

        System.out.println("Enter the new Stock Quantity: ");
        String stockQuantity = input.nextLine().trim();

        System.out.println("Enter the new Minimum Quantity: ");
        String minimumQuantity = input.nextLine().trim();

        try {
            if (newName.isEmpty() && category.isEmpty() && unitPrice.isEmpty() && stockQuantity.isEmpty() && minimumQuantity.isEmpty()) {
                System.out.println("No changes were made.");
                return;
            }
            if (newName.contains(",") || category.contains(",")) {
                System.out.println("Commas are not allowed.");
                return;
            }
            if (!newName.isEmpty()) {
                product.setProductName(newName);
            }
            if (!category.isEmpty()) {
                product.setCategory(category);
            }
            if (!unitPrice.isEmpty()) {
                double price = Double.parseDouble(unitPrice);

                if (!Double.isFinite(price) || price < 0) {
                    System.out.println("Please enter a valid, non-negative price.");
                    return;
                }

                product.setPrice(price);

            }
            if (!stockQuantity.isEmpty()) {
                product.setStockQuantity(Integer.parseInt(stockQuantity));
            }
            if (!minimumQuantity.isEmpty()) {
                product.setMinimumStock(Integer.parseInt(minimumQuantity));
            }
            if (productService.updateProduct(product)) {
                System.out.println("\nProduct update successful!");
            } else {
                System.out.println("\nFailed to update product!");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Please try again.");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid product information: " + e.getMessage());
        }
    }

    //Deleting product method
    private static void deleteProduct(Scanner input) {
        System.out.println("=============== Deleting a Product ===============");

        System.out.println("Enter Product ID: ");
        String productId = input.nextLine().trim();

        Product product = productService.getProductById(productId);

        if (product == null) {
            System.out.println("Product cannot be found.");
            return;
        }
        displayProduct(product);

        System.out.println("\nAre you sure you want to delete this product?: (y/n)");
        String choice = input.nextLine().trim();

        if (choice.equalsIgnoreCase("y")) {
            if (productService.deleteProduct(productId)) {
                System.out.println("Product successfully deleted!");
            } else {
                System.out.println("Failed to delete product.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    //ProductVariant menu
    public static void productVariantManagementMenu(Scanner input) {

        boolean running = true;

        while (running) {
            System.out.println("\n================================");
            System.out.println("   PRODUCT VARIANT MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] View Product Variants");
            System.out.println("[2] Search Product Variants");
            System.out.println("[3] Add Product Variants");
            System.out.println("[4] Update Product Variant Information");
            System.out.println("[5] Delete Product Variant");
            System.out.println("[0] Back to Main Menu");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1": {
                    viewAllProductVariants();
                    pause(input);
                    break;
                }
                case "2": {
                    searchVariants(input);
                    pause(input);
                    break;
                }
                case "3": {
                    addVariant(input);
                    pause(input);
                    break;
                }
                case "4": {
                    updateProductVariant(input);
                    pause(input);
                    break;
                }
                case "5": {
                    deleteProductVariant(input);
                    pause(input);
                    break;
                }
                case "0": {
                    running = false;
                    break;
                }
                default: {
                    System.out.println("Invalid choice");
                    break;
                }
            }
        }
    }

    //Display individual product variant
    private static void displayProductVariant(ProductVariant variant, Product product) {

        System.out.println("----------------------------------------");
        System.out.println("Variant ID   : " + variant.getVariantId());
        System.out.println("Product ID   : " + variant.getProductId());

        if (product != null) {
            System.out.println("Product Name : " + product.getProductName());
        } else {
            System.out.println("Product Name : [Parent product missing]");
        }

        System.out.println("Variant Name : " + variant.getVariantName());
        System.out.printf("Price        : PHP %.2f%n", variant.getPrice());
        System.out.println("----------------------------------------");
    }

    //View all product variants
    private static void viewAllProductVariants() {
        List<ProductVariant> variants = variantService.getAllVariants();

        if (variants.isEmpty()) {
            System.out.println("Product Variant is empty.");
            return;
        }
        System.out.println("\n============= Product Variants =============");

        for (ProductVariant variant : variants) {
            Product product = productService.getProductById(variant.getProductId());

            if (product != null) {
                displayProductVariant(variant, product);
            } else {
                System.out.println("Warning: Variant " + variant.getVariantId() + " has no existing parent product.");
            }
        }
    }

    //Search for variants
    private static void searchVariants(Scanner input) {
        System.out.println("\n============= Searching for variant =============");
        System.out.println("Enter variant name: ");
        String variantName = input.nextLine().trim();

        List<ProductVariant> results = variantService.searchVariants(variantName);

        if (results.isEmpty()) {
            System.out.println("No matching variants are found.");
            return;
        }

        System.out.println("\n============ SEARCH RESULTS ============");
        for (ProductVariant variant : results) {
            Product product = productService.getProductById(variant.getProductId());
            if (product != null) {
                displayProductVariant(variant, product);
            } else {
                System.out.println("Warning: Variant " + variant.getVariantId() + " has no existing parent product.");
            }
        }
    }

    //Adding variant
    private static void addVariant(Scanner input) {

        System.out.println("\n========== ADDING PRODUCT VARIANT ==========");

        String variantId = readRequired(input, "Enter Variant ID: ");
        String productId = readRequired(input, "Enter Parent Product ID: ");
        String variantName = readRequired(input, "Enter Variant Name: ");
        double price = readDouble(input, "Enter Variant Price: ");

        try {
            ProductVariant variant = new ProductVariant(variantId, productId, variantName, price);

            if (variantService.addProductVariant(variant)) {
                System.out.println("Product variant successfully added!");
            } else {
                System.out.println("Failed to add Product variant.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //Updating Product variant
    private static void updateProductVariant(Scanner input) {
        System.out.println("\n========== UPDATING PRODUCT VARIANT ==========");

        System.out.println("Please enter a variant ID: ");
        String variantId = input.nextLine().trim();

        ProductVariant variant = variantService.getVariantById(variantId);

        if (variant == null) {
            System.out.println("Product Variant not found.");
            return;
        }
        Product product = productService.getProductById(variant.getProductId());

        if (product == null) {
            System.out.println("Parent product not found.");
            return;
        }

        System.out.println("Current Variant Information:");
        displayProductVariant(variant, product);

        System.out.println("Leave a field blank to keep its current value.");

        System.out.println("Enter new Variant Name: ");
        String newName = input.nextLine().trim();

        System.out.println("Enter new Price: ");
        String newPrice = input.nextLine().trim();

        try {
            if (newName.isEmpty() && newPrice.isEmpty()) {
                System.out.println("No changes were made.");
                return;
            }
            if (newName.contains(",")) {
                System.out.println("Commas are not allowed in variant names.");
                return;
            }
            if (!newName.isEmpty()) {
                variant.setVariantName(newName);
            }
            if (!newPrice.isEmpty()) {
                double price = Double.parseDouble(newPrice);

                if (!Double.isFinite(price) || price < 0) {
                    System.out.println("Invalid price!");
                    return;
                }
                variant.setPrice(price);
            }
            if (variantService.updateVariant(variant)) {
                System.out.println("Updating successful!");
            } else {
                System.out.println("Updating failed.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error updating variant: " + e.getMessage());
        }
    }

    //Deleting product variant
    private static void deleteProductVariant(Scanner input) {

        System.out.println("\n========== DELETE PRODUCT VARIANT ==========");

        System.out.print("Enter Variant ID: ");
        String variantId = input.nextLine().trim();

        ProductVariant variant = variantService.getVariantById(variantId);

        if (variant == null) {
            System.out.println("No product found.");
            return;
        }
        Product product = productService.getProductById(variant.getProductId());

        displayProductVariant(variant, product);

        System.out.println("Are you sure you want to delete this variant?: (y/n)");
        String choice = input.nextLine().trim();

        if (choice.equalsIgnoreCase("y")) {
            if (variantService.deleteVariant(variantId)) {
                System.out.println("Variant deletion successful!");
            } else {
                System.out.println("Failed to delete variant.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    public static void inventoryManagementMenu(Scanner input) {
        boolean running = true;

        while (running) {

            System.out.println("\n================================");
            System.out.println("       INVENTORY MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] View all Inventory");
            System.out.println("[2] Restock Product");
            System.out.println("[3] Deduct Stock");
            System.out.println("[4] Adjust Stock");
            System.out.println("[5] View Low-Stock Products");
            System.out.println("[6] View Inventory Logs");
            System.out.println("[0] Back to Main Menu");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    viewAllInventory();
                    pause(input);
                    break;

                case "2":
                    restockProduct(input);
                    pause(input);
                    break;

                case "3":
                    deductStock(input);
                    pause(input);
                    break;

                case "4":
                    adjustStock(input);
                    pause(input);
                    break;

                case "5":
                    viewAllLowStock();
                    pause(input);
                    break;

                case "6":
                    viewInventoryLogs();
                    pause(input);
                    break;

                case "0":
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
                    pause(input);
                    break;
            }
        }
    }

    //Inventory management methods
    private static void viewAllInventory() {
        List<Product> items = productService.getAllProducts();

        if (items == null || items.isEmpty()) {
            System.out.println("\nNo products found.");
            return;
        }
        System.out.println("\n============================== INVENTORY =================================");
        System.out.printf("%-10s %-22s %-12s %-12s %-12s%n",
                "ID", "Product", "Stock", "Minimum", "Status");
        System.out.println("----------------------------------------------------------------------------");

        for (Product product : items) {
            String status = product.getStockQuantity() <= product.getMinimumStock()
                    ? "LOW STOCK" : "In Stock";

            System.out.printf("%-10s %-22s %-12d %-12d %-12s%n", product.getProductId(), product.getProductName(), product.getStockQuantity(), product.getMinimumStock(), status);
        }
    }

    //Restocking method
    private static void restockProduct(Scanner input) {
        System.out.println("\n========== RESTOCK PRODUCT ==========");

        String productId = readRequired(input, "Enter Product ID: ");

        Product product = productService.getProductById(productId);

        if (product == null) {
            System.out.println("Product not found");
            return;
        }
        System.out.println("Product: " + product.getProductName());
        System.out.println("Current stock available: " + product.getStockQuantity());

        int quantity = readPositiveInt(input, "Enter quantity to add: ");

        if (inventoryManager.restockProduct(productId, quantity)) {
            System.out.println("Restocking successful!");
            System.out.println("New stock: " + productService.getProductById(productId).getStockQuantity());
        } else {
            System.out.println("\nRestocking failed.");
        }
    }

    //Deducting stock method
    private static void deductStock(Scanner input) {
        System.out.println("\n========== DEDUCT STOCK ==========");

        String productId = readRequired(input, "Enter Product ID: ");

        Product product = productService.getProductById(productId);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }
        System.out.println("Product: " + product.getProductName());
        System.out.println("Current stock available: " + product.getStockQuantity());

        int quantity = readPositiveInt(input, "Enter quantity to deduct: ");

        if (inventoryManager.deductStock(productId, quantity)) {
            System.out.println("Stock deduction successful!");
            System.out.println("New stock: " + productService.getProductById(productId).getStockQuantity());
        } else {
            System.out.println("\nStock deduction failed.");
        }
    }


    //Adjusting product method
    private static void adjustStock(Scanner input) {
        System.out.println("\n========== ADJUST STOCK ==========");

        String productId = readRequired(input, "Enter Product ID: ");

        Product product = productService.getProductById(productId);

        if (product == null) {
            System.out.println("Product is not found");
            return;
        }
        System.out.println("Product: " + product.getProductName());
        System.out.println("Current stock: " + product.getStockQuantity());

        int newStock = readInt(input, "Enter the correct stock quantity: ");

        if (newStock == product.getStockQuantity()) {
            System.out.println("Current stock is already the same!");
            return;
        }

        if (inventoryManager.adjustStock(productId, newStock)) {
            System.out.println("Stock adjusted successfully!");
            System.out.println("New stock: " + productService.getProductById(productId).getStockQuantity());
        } else {
            System.out.println("\nStock adjusting failed.");
        }
    }

    //View all low-stock products method
    private static void viewAllLowStock() {
        List<Product> lowStock = inventoryManager.getLowStockProduct();

        if (lowStock.isEmpty()) {
            System.out.println("\nNo low-stock product at the moment.");
            return;
        }
        System.out.println("\n============= LOW-STOCK PRODUCTS =============");
        for (Product product : lowStock) {
            displayProduct(product);
        }
    }

    //Viewing inventory logs method
    private static void viewInventoryLogs() {
        List<InventoryLog> logs = inventoryLogRepository.readInventoryLogs();

        if (logs.isEmpty()) {
            System.out.println("Inventory logs is empty!");
            return;
        }
        System.out.println("\n=========================== INVENTORY LOGS ===========================");
        System.out.printf("%-8s %-10s %-12s %-8s %-8s %-8s %-20s%n", "Log", "Product", "Type", "Change", "Before", "After", "Date");
        System.out.println("----------------------------------------------------------------------");

        for (InventoryLog log : logs) {
            System.out.printf("%-8s %-10s %-12s %-8d %-8d %-8d %-20s%n",
                    log.getLogId(), log.getProductId(), log.getChangeType(), log.getQuantityChanged(), log.getPreviousStock(), log.getNewStock(), log.getLogDate());
        }
    }


    public static void orderManagementMenu(Scanner input) {
        boolean running = true;

        while (running) {
            System.out.println("\n================================");
            System.out.println("        ORDER MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] Create New Order");
            System.out.println("[2] View All Orders");
            System.out.println("[3] View Order Details");
            System.out.println("[4] Cancel Order");
            System.out.println("[0] Back to Main Menu");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    createOrder(input);
                    pause(input);
                    break;

                case "2":
                    viewAllOrders();
                    pause(input);
                    break;

                case "3":
                    viewOrderDetails(input);
                    pause(input);
                    break;

                case "4":
                    cancelOrder(input);
                    pause(input);
                    break;

                case "0":
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
                    pause(input);
                    break;
            }
        }
    }

    //Creating an order
    private static void createOrder(Scanner input) {
        System.out.println("\n========== NEW ORDER ==========");

        String orderId = orderProcessor.getNextOrderId();
        List<OrderItem> cart = new ArrayList<>();

        while (true) {
            String productId = readRequired(input, "Enter Product ID (or type DONE to finish): ");

            if (productId.equalsIgnoreCase("DONE")) {
                break;
            }

            Product product = productService.getProductById(productId);

            if (product == null) {
                System.out.println("Product not found.");
                continue;
            }

            //Stock left after what is already in the cart
            int available = product.getStockQuantity() - quantityInCart(cart, product.getProductId());

            if (available <= 0) {
                System.out.println(product.getProductName() + " is out of stock.");
                continue;
            }

            //Regular price, unless the user picks a variant
            String variantId = null;
            String variantName = null;
            double price = product.getPrice();

            ProductVariant variant = chooseVariant(input, product);

            if (variant != null) {
                variantId = variant.getVariantId();
                variantName = variant.getVariantName();
                price = variant.getPrice();
            }

            System.out.println("Available: " + available);
            int quantity = readPositiveInt(input, "Enter quantity: ");

            if (quantity > available) {
                System.out.println("Not enough stock. Only " + available + " left.");
                continue;
            }

            String itemId = orderId + "-" + (cart.size() + 1);
            cart.add(new OrderItem(itemId, orderId, product.getProductId(), product.getProductName(), variantId, variantName, quantity, price));
            printItems(cart);
        }

        if (cart.isEmpty()) {
            System.out.println("No items were added. Order cancelled.");
            return;
        }

        System.out.println("\nPlace this order? (y/n)");
        String choice = input.nextLine().trim();

        if (!choice.equalsIgnoreCase("y")) {
            System.out.println("Order cancelled.");
            return;
        }

        if (orderProcessor.placeOrder(orderId, cart)) {
            System.out.println("\nOrder " + orderId + " placed successfully!");
        } else {
            System.out.println("\nThe order could not be placed.");
        }
    }

    //Lets the user pick a variant, if the product has any. Returns null for the regular product.
    private static ProductVariant chooseVariant(Scanner input, Product product) {
        List<ProductVariant> variants = variantService.getVariantByProductId(product.getProductId());

        if (variants == null || variants.isEmpty()) {
            return null;
        }

        System.out.println("\nChoose an option for " + product.getProductName() + ":");
        System.out.printf("[0] Regular - PHP %.2f%n", product.getPrice());

        for (int i = 0; i < variants.size(); i++) {
            System.out.printf("[%d] %s - PHP %.2f%n", i + 1, variants.get(i).getVariantName(), variants.get(i).getPrice());
        }

        while (true) {
            int choice = readInt(input, "Enter option: ");

            if (choice == 0) {
                return null;
            }
            if (choice <= variants.size()) {
                return variants.get(choice - 1);
            }
            System.out.println("Please choose one of the options above.");
        }
    }

    //How many of a product are already in the cart
    private static int quantityInCart(List<OrderItem> cart, String productId) {
        int total = 0;

        for (OrderItem item : cart) {
            if (item.getProductId().equalsIgnoreCase(productId)) {
                total += item.getQuantity();
            }
        }
        return total;
    }

    //Prints a list of order items with the total (used for the cart and for order details)
    private static void printItems(List<OrderItem> items) {
        System.out.println("\n--------------------------------------------------");
        double total = 0;

        for (OrderItem item : items) {
            String name = item.getProductName();

            if (item.getVariantName() != null) {
                name += " (" + item.getVariantName() + ")";
            }
            System.out.printf("%-28s %3d x PHP %-7.2f = PHP %.2f%n", name, item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
            total += item.getSubtotal();
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("TOTAL: PHP %.2f%n", total);
    }

    //Viewing all orders
    private static void viewAllOrders() {
        List<Order> orders = orderService.getAllOrder();

        if (orders.isEmpty()) {
            System.out.println("\nNo orders found.");
            return;
        }

        System.out.println("\n============== ORDER LIST ==============");
        System.out.printf("%-10s %-22s %-12s%n", "Order ID", "Date", "Total");
        System.out.println("----------------------------------------");

        for (Order order : orders) {
            System.out.printf("%-10s %-22s PHP %-8.2f%n", order.getOrderId(), order.getOrderDate().format(orderDateFormat), order.getTotalAmount());
        }
    }

    //Shows one order and its items
    private static void showOrder(Order order) {
        System.out.println("\nOrder ID : " + order.getOrderId());
        System.out.println("Date     : " + order.getOrderDate().format(orderDateFormat));
        printItems(orderProcessor.getItemsForOrder(order.getOrderId()));
    }

    //Viewing one order
    private static void viewOrderDetails(Scanner input) {
        System.out.println("\n========== ORDER DETAILS ==========");

        String orderId = readRequired(input, "Enter Order ID: ");
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            System.out.println("Order not found.");
            return;
        }
        showOrder(order);
    }

    //Cancelling an order (the stock is put back)
    private static void cancelOrder(Scanner input) {
        System.out.println("\n========== CANCEL ORDER ==========");

        String orderId = readRequired(input, "Enter Order ID: ");
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            System.out.println("Order not found.");
            return;
        }
        showOrder(order);

        System.out.println("\nThis will remove the order and put its items back in stock.");
        System.out.println("Are you sure? (y/n)");
        String choice = input.nextLine().trim();

        if (choice.equalsIgnoreCase("y")) {
            if (orderProcessor.cancelOrder(order.getOrderId())) {
                System.out.println("Order cancelled and stock restored.");
            } else {
                System.out.println("Failed to cancel the order.");
            }
        } else {
            System.out.println("Cancellation aborted.");
        }
    }

    public static void salesManagementMenu(Scanner input) {
        boolean running = true;

        while (running) {
            System.out.println("\n================================");
            System.out.println("        SALES MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] Sales Summary");
            System.out.println("[2] Daily Sales");
            System.out.println("[3] Low-Stock Report");
            System.out.println("[0] Back to Main Menu");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    viewSalesSummary();
                    pause(input);
                    break;

                case "2":
                    viewDailySales(input);
                    pause(input);
                    break;

                case "3":
                    viewLowStockReport();
                    pause(input);
                    break;

                case "0":
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
                    pause(input);
                    break;
            }
        }
    }

    //Total sales and number of orders
    private static void viewSalesSummary() {
        System.out.println("\n========== SALES SUMMARY ==========");
        System.out.println("Total Orders : " + reportService.getTotalOrders());
        System.out.printf("Total Sales  : PHP %.2f%n", reportService.getTotalSales());
    }

    //Sales for one day
    private static void viewDailySales(Scanner input) {
        System.out.println("\n========== DAILY SALES ==========");
        System.out.println("Enter a date (yyyy-MM-dd), or press ENTER for today: ");
        String text = input.nextLine().trim();

        LocalDate date;

        try {
            date = text.isEmpty() ? LocalDate.now() : LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date. Please use the format yyyy-MM-dd, for example 2026-12-07.");
            return;
        }

        System.out.println("\nDate   : " + date);
        System.out.println("Orders : " + orderService.getOrdersByDate(date).size());
        System.out.printf("Sales  : PHP %.2f%n", reportService.getDailySales(date));
    }

    //Products at or below their minimum stock
    private static void viewLowStockReport() {
        List<Product> lowStock = reportService.getLowStockReport();

        if (lowStock.isEmpty()) {
            System.out.println("\nNo low-stock products.");
            return;
        }
        System.out.println("\n============= LOW-STOCK REPORT =============");
        for (Product product : lowStock) {
            displayProduct(product);
        }
    }

    public static void pause(Scanner input) {
        System.out.println("Please press ENTER to continue...");
        input.nextLine();
    }
}