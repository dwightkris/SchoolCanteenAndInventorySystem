package edu.schoolcanteensystem.ui;

import edu.schoolcanteensystem.storage.ProductRepository;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.services.ProductService;

import java.sql.SQLOutput;
import java.time.LocalDateTime;
import java.util.*;

public class AdminMenuMethods {

    //Initializing dependencies.
    private static final ProductRepository productRepository = new ProductRepository();
    private static final ProductService productService = new ProductService(productRepository);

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
        int unitPrice = readInt(input, "How much will this sell for?: ");
        int stockQuantity = readInt(input, "Enter stock quantity: ");
        int minimumQuantity = readInt(input, "Enter minimum quantity: ");

        try {
            Product product = new Product(productId, productName, category, unitPrice, stockQuantity, minimumQuantity);

            if (productService.addProduct(product)) {
                System.out.println("\nProduct" + productName + " successfully added!");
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
            if (!newName.isEmpty()) {
                product.setProductName(newName);
            }
            if (!category.isEmpty()) {
                product.setCategory(category);
            }
            if (!unitPrice.isEmpty()) {
                product.setPrice(Double.parseDouble(unitPrice));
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
            System.out.println("[6] Back to Main Menu");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine();

        }
    }

    public static void inventoryManagementMenu(Scanner input) {
        //inventorymanagementMenu method
    }

    public static void orderManagementMenu(Scanner input) {
        //OrdermanagementMenu method
    }

    public static void salesManagementMenu(Scanner input) {
        //salesManagmentMenu method
    }

    public static void pause(Scanner input) {
        System.out.println("Please press ENTER to continue...");
        input.nextLine();
    }
}