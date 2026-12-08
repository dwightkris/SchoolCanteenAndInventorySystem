package edu.schoolcanteensystem.ui;

import edu.schoolcanteensystem.models.Order;
import edu.schoolcanteensystem.models.OrderItem;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.models.ProductVariant;
import edu.schoolcanteensystem.services.CartService;
import edu.schoolcanteensystem.services.InventoryManager;
import edu.schoolcanteensystem.services.OrderProcessor;
import edu.schoolcanteensystem.services.ProductService;
import edu.schoolcanteensystem.services.ProductVariantService;
import edu.schoolcanteensystem.storage.InventoryLogRepository;
import edu.schoolcanteensystem.storage.OrderItemRepository;
import edu.schoolcanteensystem.storage.OrderRepository;
import edu.schoolcanteensystem.storage.ProductRepository;
import edu.schoolcanteensystem.storage.ProductVariantRepository;

import java.nio.file.Path;
import java.util.*;

//The customer screens. They only show things and read input.
//The rules (stock, prices, the order itself) are handled by CartService and OrderProcessor.
public class CustomerMenu {

    private static final ProductRepository productRepository = new ProductRepository();
    private static final ProductService productService = new ProductService(productRepository);

    private static final ProductVariantRepository variantRepository = new ProductVariantRepository();
    private static final ProductVariantService variantService = new ProductVariantService(variantRepository);

    private static final InventoryLogRepository inventoryLogRepository = new InventoryLogRepository(Path.of("data", "inventory_logs.csv"));
    private static final InventoryManager inventoryManager = new InventoryManager(productRepository, inventoryLogRepository);
    private static final OrderProcessor orderProcessor = new OrderProcessor(new OrderRepository(), new OrderItemRepository(), productRepository, variantRepository, inventoryManager);

    private static final CartService cart = new CartService(productRepository);

    //Gets every product from product.csv, grouped by category (nothing is hardcoded)
    public static List<Product> getMenuProducts() {
        List<Product> all = productService.getAllProducts();
        List<String> categories = new ArrayList<>();

        for (Product product : all) {
            boolean alreadyListed = false;

            for (String category : categories) {
                if (category.equalsIgnoreCase(product.getCategory())) {
                    alreadyListed = true;
                }
            }
            if (!alreadyListed) {
                categories.add(product.getCategory());
            }
        }

        List<Product> menu = new ArrayList<>();

        for (String category : categories) {
            for (Product product : all) {
                if (product.getCategory().equalsIgnoreCase(category)) {
                    menu.add(product);
                }
            }
        }
        return menu;
    }

    //Shows all products with their variants. The number in front of each product is what the customer types.
    public static void printMenu(List<Product> menu) {
        //Read all variants once, then group them by product
        Map<String, List<ProductVariant>> variantsByProduct = new HashMap<>();

        for (ProductVariant variant : variantService.getAllVariants()) {
            variantsByProduct.computeIfAbsent(variant.getProductId().toUpperCase(), key -> new ArrayList<>()).add(variant);
        }

        String lastCategory = "";

        for (int i = 0; i < menu.size(); i++) {
            Product product = menu.get(i);

            if (!product.getCategory().equalsIgnoreCase(lastCategory)) {
                System.out.println("\n--- " + product.getCategory().toUpperCase() + " ---");
                lastCategory = product.getCategory();
            }

            int available = cart.getAvailable(product);

            System.out.printf("%3d. %-22s PHP %-7.2f %s%n", i + 1, product.getProductName(), product.getPrice(),
                    available > 0 ? available + " left" : "SOLD OUT");

            for (ProductVariant variant : variantsByProduct.getOrDefault(product.getProductId().toUpperCase(), new ArrayList<>())) {
                System.out.printf("       - %-18s PHP %.2f%n", variant.getVariantName(), variant.getPrice());
            }
        }
    }

    public static int getCartItemCount() {
        return cart.getItemCount();
    }

    //Asks for the option and quantity of one product, then adds it to the cart
    public static void addProductToCart(Scanner input, Product product) {
        if (cart.getAvailable(product) <= 0) {
            System.out.println("\nSorry, " + product.getProductName() + " is sold out.");
            return;
        }

        ProductVariant variant = chooseVariant(input, product);
        int quantity = readQuantity(input, "Enter quantity: ");

        String problem = cart.addItem(product, variant, quantity);

        if (problem != null) {
            System.out.println("\n" + problem);
        } else {
            System.out.println("\n" + quantity + " x " + product.getProductName() + (variant == null ? "" : " (" + variant.getVariantName() + ")") + " added to your cart.");
        }
    }

    //Lets the customer pick an option, if the product has any. Returns null for the regular product.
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
            int choice = readNumber(input, "Enter option: ");

            if (choice == 0) {
                return null;
            }
            if (choice <= variants.size()) {
                return variants.get(choice - 1);
            }
            System.out.println("Please choose one of the options above.");
        }
    }

    //Shows the cart. The customer can place the order, remove an item, or clear the cart.
    public static void checkout(Scanner input) {
        while (true) {
            if (cart.isEmpty()) {
                System.out.println("\nYour cart is empty.");
                return;
            }

            System.out.println("\n========== YOUR CART ==========");
            System.out.println("--------------------------------------------------");

            int number = 1;
            for (CartService.CartLine line : cart.getLines()) {
                System.out.printf("%d. %-28s %3d x PHP %-7.2f = PHP %.2f%n", number++, line.displayName(), line.quantity(), line.unitPrice(), line.subtotal());
            }
            System.out.println("--------------------------------------------------");
            System.out.printf("TOTAL: PHP %.2f%n", cart.getTotal());

            System.out.println("[1] Place Order");
            System.out.println("[2] Remove an Item");
            System.out.println("[3] Clear Cart");
            System.out.println("[0] Back to Menu");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine().trim();

            switch (choice) {
                case "1": {
                    Order order = orderProcessor.placeOrder(cart.getLines());

                    if (order == null) {
                        System.out.println("\nYour order could not be placed. Please check your cart.");
                        break;
                    }
                    printReceipt(order);
                    cart.clear();
                    return;
                }
                case "2": {
                    int line = readNumber(input, "Enter the number of the item to remove: ");

                    if (cart.removeLine(line)) {
                        System.out.println("Item removed.");
                    } else {
                        System.out.println("There is no item with that number.");
                    }
                    break;
                }
                case "3": {
                    cart.clear();
                    System.out.println("Your cart is now empty.");
                    return;
                }
                case "0": {
                    return;
                }
                default: {
                    System.out.println("Invalid choice. Please try again.");
                    break;
                }
            }
        }
    }

    //Prints the receipt from what was really saved
    private static void printReceipt(Order order) {
        System.out.println("\n========== RECEIPT ==========");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("--------------------------------------------------");

        for (OrderItem item : orderProcessor.getItemsForOrder(order.getOrderId())) {
            String name = item.getVariantName() == null ? item.getProductName() : item.getProductName() + " (" + item.getVariantName() + ")";
            System.out.printf("%-28s %3d x PHP %-7.2f = PHP %.2f%n", name, item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
        }
        System.out.println("--------------------------------------------------");
        System.out.printf("TOTAL: PHP %.2f%n", order.getTotalAmount());
        System.out.println("Thank you! Please keep your order ID.");
    }

    //Reads a whole number (0 or higher)
    private static int readNumber(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);

            try {
                int number = Integer.parseInt(input.nextLine().trim());

                if (number >= 0) {
                    return number;
                }
                System.out.println("Please enter 0 or a positive number.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    //Reads a quantity (1 or higher)
    private static int readQuantity(Scanner input, String prompt) {
        while (true) {
            int number = readNumber(input, prompt);

            if (number > 0) {
                return number;
            }
            System.out.println("Please enter a number greater than zero.");
        }
    }
}