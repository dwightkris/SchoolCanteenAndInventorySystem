package edu.schoolcanteensystem.ui;

import edu.schoolcanteensystem.storage.ProductRepository;
import edu.schoolcanteensystem.models.Product;
import edu.schoolcanteensystem.services.ProductService;

import java.time.LocalDateTime;
import java.util.*;

public class AdminMenuMethods {

    //Initializing dependencies.
    private static final ProductRepository productRepository = new ProductRepository();
    private static final ProductService productService = new ProductService(productRepository);

    //Methods for AdminPanel
    public static void productManagmentMenu(Scanner input) {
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
                    pause(input);
                    break;
                }
                case "2": {
                    //searchProducts();
                    pause(input);
                    break;
                }
                case "3": {
                    //addProducts();
                    pause(input);
                    break;
                }
                case "4": {
                    //updateProducts();
                    pause(input);
                    break;
                }
                case "5": {
                    //deleteProduct();
                    pause(input);
                    break;
                }
                case "0": {
                    break;
                }
            }
        }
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


    public static void productVariantManagementMenu(Scanner input) {
        //ProductVariantManagement method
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
        //Helper method
    }
}