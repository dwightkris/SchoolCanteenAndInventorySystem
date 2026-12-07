package edu.schoolcanteensystem.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import edu.schoolcanteensystem.models.*;
import edu.schoolcanteensystem.services.*;
import edu.schoolcanteensystem.storage.*;
import edu.schoolcanteensystem.storage.*;
import edu.schoolcanteensystem.storage.*;


public class AdminPanel {

    // ANSI colors
    static String reset = "\u001B[0m";
    static String yellow = "\u001B[33m";
    static String red = "\u001B[31m";
    private static final ReportService reportService =
            new ReportService(new OrderRepository(), new OrderItemRepository(), new ProductRepository());

    public static void showDashboard() {
        List<Product> products = reportService.getInventorySummary();

        int totalStock = 0;
        for (Product product : products) {
            totalStock += product.getStockQuantity();
        }
        int lowStockCount = reportService.getLowStockReport().size();
        double totalSales = reportService.getTotalSales();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMMM d, yyyy | hh:mm a");

        String currentDateTime = LocalDateTime.now().format(formatter);

            System.out.println(yellow + "\n========================================");
            System.out.println("             ADMIN DASHBOARD");
            System.out.println("========================================");
            System.out.println("Total Products        : " + products.size());
            System.out.println("Total Available Stock : " + totalStock);
            System.out.println("Low-Stock Items       : " + lowStockCount);
            System.out.printf("Total Sales           : PHP %.2f%n", totalSales);
            System.out.println("Date and Time         : " + currentDateTime);
            System.out.println("========================================");
        }

    public static void showAdminMainMenu(Scanner input) {

        boolean running = true;

        while (running) {

            showDashboard();

            System.out.println(red + "\n========================================");
            System.out.println("              ADMIN PANEL");
            System.out.println("========================================" + reset);

            System.out.println(yellow + "  [1] " + reset + "Product Management");
            System.out.println(yellow + "  [2] " + reset + "Product Variant Management");
            System.out.println(yellow + "  [3] " + reset + "Inventory Management");
            System.out.println(yellow + "  [4] " + reset + "Order Management");
            System.out.println(yellow + "  [5] " + reset + "Sales and Reports");
            System.out.println(yellow + "  [0] " + reset + "Exit");

            System.out.println(red + "========================================" + reset);
            System.out.print("  Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1": {
                    AdminMenuMethods.productManagementMenu(input);
                    break;
                }
                case "2": {
                    AdminMenuMethods.productVariantManagementMenu(input);
                    break;
                }
                case "3": {
                    AdminMenuMethods.inventoryManagementMenu(input);
                    break;
                }
                case "4": {
                    AdminMenuMethods.orderManagementMenu(input);
                    break;
                }
                case "5": {
                    AdminMenuMethods.salesManagementMenu(input);
                    break;
                }
                case "0": {
                    running = false;
                    break;
                }
                default: {
                    System.out.println("Invalid choice. Please try again.");
                }
            }
        }
    }
}