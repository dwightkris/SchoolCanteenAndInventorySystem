package edu.schoolcanteensystem.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class AdminDashboard {

    private static final Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            showMainMenu();

            System.out.print("Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    productManagementMenu();
                    break;
                case "2":
                    variantManagementMenu();
                    break;
                case "3":
                    inventoryManagement(input);
                    input.nextLine();
                    break;
                case "4":
                    orderManagement(input);
                    input.nextLine();
                    break;
                case "5":
                    salesReports(input);
                    input.nextLine();
                    break;
                case "6":
                    running = false;
                    System.out.println("\nExiting Admin Dashboard...");
                    break;
                default:
                    System.out.println("\nInvalid choice. Please choose a number from 1 to 6.");
                    pause();
            }
        }

        input.close();
    }

    private static void showDashboard() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMMM d, yyyy | hh:mm a");

        String currentDateTime = LocalDateTime.now().format(formatter);

        System.out.println("\n========================================");
        System.out.println("             ADMIN DASHBOARD");
        System.out.println("========================================");
        System.out.println("Total Products        : 0");
        System.out.println("Total Available Stock : 0");
        System.out.println("Low-Stock Items       : 0");
        System.out.println("Total Sales           : PHP 0");
        System.out.println("Date and Time         : " + currentDateTime);
        System.out.println("========================================");
    }

    private static void showMainMenu() {
        System.out.println("\nMAIN MENU");
        System.out.println("1. Product Management");
        System.out.println("2. Product Variant Management");
        System.out.println("3. Inventory Management");
        System.out.println("4. Order Management");
        System.out.println("5. Sales and Reports");
        System.out.println("6. Exit");
    }

    private static void productManagementMenu() {
        boolean backToDashboard = false;

        while (!backToDashboard) {
            System.out.println("\n================================");
            System.out.println("       PRODUCT MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] View Products");
            System.out.println("[2] Search Products");
            System.out.println("[3] Add Products");
            System.out.println("[4] Update Product Information");
            System.out.println("[5] Delete Product");
            System.out.println("[6] Manage Product Variants");
            System.out.println("[7] Back to Main Menu");
            System.out.println("================================");

            System.out.print("Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {
                case "1":
                    System.out.println("Viewing Products...");
                    pause();
                    break;
                case "2":
                    System.out.println("Searching Products...");
                    pause();
                    break;
                case "3":
                    System.out.println("Adding Products...");
                    pause();
                    break;
                case "4":
                    System.out.println("Updating Product Information...");
                    pause();
                    break;
                case "5":
                    System.out.println("Deleting Product...");
                    pause();
                    break;
                case "6":
                    variantManagementMenu();
                    break;
                case "7":
                    backToDashboard = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please choose a number from 1 to 7.");
                    pause();
            }
        }
    }

    private static void variantManagementMenu() {
        boolean backToDashboard = false;

        while (!backToDashboard) {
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

            switch (choice) {
                case "1":
                    System.out.println("Viewing Product Variants...");
                    pause();
                    break;
                case "2":
                    System.out.println("Searching Product Variants...");
                    pause();
                    break;
                case "3":
                    System.out.println("Adding Product Variants...");
                    pause();
                    break;
                case "4":
                    System.out.println("Updating Product Variant Information...");
                    pause();
                    break;
                case "5":
                    System.out.println("Deleting Product Variant...");
                    pause();
                    break;
                case "6":
                    backToDashboard = true;
                    break;
                default:
                    System.out.println("Invalid choice. Please choose a number from 1 to 6.");
                    pause();
            }
        }
    }

    // INVENTORY MANAGEMENT
    public static void inventoryManagement(Scanner sc) {
        int choice;

        String[] products = {"T-Shirt", "Hoodie", "Cap"};
        int[] stocks = {50, 5, 30};
        int[] minimumStocks = {10, 10, 10};

        do {
            System.out.println("\n================================");
            System.out.println("       INVENTORY MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] View Inventory");
            System.out.println("[2] Restock Product");
            System.out.println("[3] Deduct Stock");
            System.out.println("[4] View Low-Stock Products");
            System.out.println("[5] Update Minimum Stock");
            System.out.println("[6] Inventory Logs");
            System.out.println("[7] Back to Main Menu");
            System.out.println("================================");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("\nINVENTORY LIST");
                    for (int i = 0; i < products.length; i++) {
                        System.out.println(products[i] + " - Stock: " + stocks[i]);
                    }
                    break;

                case 2:
                    System.out.println("\nSELECT PRODUCT");
                    for (int i = 0; i < products.length; i++) {
                        System.out.println("[" + (i + 1) + "] " + products[i]);
                    }

                    System.out.print("Enter product number: ");
                    int restockProduct = sc.nextInt();

                    if (restockProduct >= 1 && restockProduct <= products.length) {
                        System.out.print("Enter quantity to add: ");
                        int add = sc.nextInt();

                        if (add > 0) {
                            stocks[restockProduct - 1] += add;
                            System.out.println("Stock successfully added!");
                        } else {
                            System.out.println("Invalid quantity!");
                        }
                    } else {
                        System.out.println("Product not found!");
                    }
                    break;

                case 3:
                    System.out.println("\nSELECT PRODUCT");
                    for (int i = 0; i < products.length; i++) {
                        System.out.println("[" + (i + 1) + "] " + products[i]);
                    }

                    System.out.print("Enter product number: ");
                    int deductProduct = sc.nextInt();

                    if (deductProduct >= 1 && deductProduct <= products.length) {
                        System.out.print("Enter quantity to deduct: ");
                        int deduct = sc.nextInt();

                        int index = deductProduct - 1;

                        if (deduct > 0 && deduct <= stocks[index]) {
                            stocks[index] -= deduct;
                            System.out.println("Stock successfully deducted!");
                        } else {
                            System.out.println("Invalid quantity or insufficient stock!");
                        }
                    } else {
                        System.out.println("Product not found!");
                    }
                    break;

                case 4:
                    System.out.println("\nLOW-STOCK PRODUCTS");
                    boolean found = false;

                    for (int i = 0; i < products.length; i++) {
                        if (stocks[i] <= minimumStocks[i]) {
                            System.out.println(products[i] + " - Stock: " + stocks[i]);
                            found = true;
                        }
                    }

                    if (!found) {
                        System.out.println("No low-stock products!");
                    }
                    break;

                case 5:
                    System.out.println("\nSELECT PRODUCT");
                    for (int i = 0; i < products.length; i++) {
                        System.out.println("[" + (i + 1) + "] " + products[i]);
                    }

                    System.out.print("Enter product number: ");
                    int updateProduct = sc.nextInt();

                    if (updateProduct >= 1 && updateProduct <= products.length) {
                        System.out.print("Enter new minimum stock: ");
                        int newMinimum = sc.nextInt();

                        if (newMinimum >= 0) {
                            minimumStocks[updateProduct - 1] = newMinimum;
                            System.out.println("Minimum stock updated!");
                        } else {
                            System.out.println("Invalid minimum stock!");
                        }
                    } else {
                        System.out.println("Product not found!");
                    }
                    break;

                case 6:
                    System.out.println("\nINVENTORY LOGS");
                    System.out.println("Current stock records:");
                    for (int i = 0; i < products.length; i++) {
                        System.out.println(products[i] + " - " + stocks[i]);
                    }
                    System.out.println("Note: Full transaction history is not yet implemented.");
                    break;

                case 7:
                    System.out.println("Returning to Admin Dashboard...");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 7);
    }

    // ORDER MANAGEMENT
    public static void orderManagement(Scanner sc) {
        int choice;

        String[] orderIDs = {"ORD-001", "ORD-002", "ORD-003"};
        String[] customers = {"Customer A", "Customer B", "Customer C"};
        String[] statuses = {"Pending", "Confirmed", "Completed"};
        double[] totals = {1500.00, 2500.00, 1000.00};

        do {
            System.out.println("\n================================");
            System.out.println("         ORDER MANAGEMENT");
            System.out.println("================================");
            System.out.println("[1] View All Orders");
            System.out.println("[2] Search Orders");
            System.out.println("[3] View Order Details");
            System.out.println("[4] Confirm Orders");
            System.out.println("[5] Complete Order");
            System.out.println("[6] Cancel Order");
            System.out.println("[7] Back to Main Menu");
            System.out.println("================================");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("\nALL ORDERS");
                    for (int i = 0; i < orderIDs.length; i++) {
                        System.out.println(orderIDs[i] + " | "
                                + customers[i] + " | "
                                + statuses[i] + " | PHP "
                                + totals[i]);
                    }
                    break;

                case 2:
                    sc.nextLine();
                    System.out.print("Enter Order ID: ");
                    String search = sc.nextLine();
                    boolean orderFound = false;

                    for (int i = 0; i < orderIDs.length; i++) {
                        if (orderIDs[i].equalsIgnoreCase(search)) {
                            System.out.println("Order Found!");
                            System.out.println("Customer: " + customers[i]);
                            System.out.println("Status: " + statuses[i]);
                            System.out.println("Total: PHP " + totals[i]);
                            orderFound = true;
                            break;
                        }
                    }

                    if (!orderFound) {
                        System.out.println("Order not found!");
                    }
                    break;

                case 3:
                    sc.nextLine();
                    System.out.print("Enter Order ID: ");
                    String detailID = sc.nextLine();
                    boolean detailFound = false;

                    for (int i = 0; i < orderIDs.length; i++) {
                        if (orderIDs[i].equalsIgnoreCase(detailID)) {
                            System.out.println("\nORDER DETAILS");
                            System.out.println("Order ID: " + orderIDs[i]);
                            System.out.println("Customer: " + customers[i]);
                            System.out.println("Status: " + statuses[i]);
                            System.out.println("Total: PHP " + totals[i]);
                            detailFound = true;
                            break;
                        }
                    }

                    if (!detailFound) {
                        System.out.println("Order not found!");
                    }
                    break;

                case 4:
                    sc.nextLine();
                    System.out.print("Enter Order ID to confirm: ");
                    String confirmID = sc.nextLine();
                    boolean confirmFound = false;

                    for (int i = 0; i < orderIDs.length; i++) {
                        if (orderIDs[i].equalsIgnoreCase(confirmID)) {
                            confirmFound = true;

                            if (statuses[i].equals("Pending")) {
                                statuses[i] = "Confirmed";
                                System.out.println("Order successfully confirmed!");
                            } else {
                                System.out.println("Only pending orders can be confirmed!");
                            }
                            break;
                        }
                    }

                    if (!confirmFound) {
                        System.out.println("Order not found!");
                    }
                    break;

                case 5:
                    sc.nextLine();
                    System.out.print("Enter Order ID to complete: ");
                    String completeID = sc.nextLine();
                    boolean completeFound = false;

                    for (int i = 0; i < orderIDs.length; i++) {
                        if (orderIDs[i].equalsIgnoreCase(completeID)) {
                            completeFound = true;

                            if (statuses[i].equals("Confirmed")) {
                                statuses[i] = "Completed";
                                System.out.println("Order successfully completed!");
                            } else {
                                System.out.println("Only confirmed orders can be completed!");
                            }
                            break;
                        }
                    }

                    if (!completeFound) {
                        System.out.println("Order not found!");
                    }
                    break;

                case 6:
                    sc.nextLine();
                    System.out.print("Enter Order ID to cancel: ");
                    String cancelID = sc.nextLine();
                    boolean cancelFound = false;

                    for (int i = 0; i < orderIDs.length; i++) {
                        if (orderIDs[i].equalsIgnoreCase(cancelID)) {
                            cancelFound = true;

                            if (!statuses[i].equals("Completed")
                                    && !statuses[i].equals("Cancelled")) {
                                statuses[i] = "Cancelled";
                                System.out.println("Order successfully cancelled!");
                            } else {
                                System.out.println("Order cannot be cancelled!");
                            }
                            break;
                        }
                    }

                    if (!cancelFound) {
                        System.out.println("Order not found!");
                    }
                    break;

                case 7:
                    System.out.println("Returning to Admin Dashboard...");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 7);
    }

    // SALES AND REPORTS
    public static void salesReports(Scanner sc) {
        int choice;

        String[] orderIDs = {"ORD-001", "ORD-002", "ORD-003"};
        String[] statuses = {"Pending", "Confirmed", "Completed"};
        double[] totals = {1500.00, 2500.00, 1000.00};

        do {
            System.out.println("\n================================");
            System.out.println("         SALES AND REPORTS");
            System.out.println("================================");
            System.out.println("[1] Daily Sales");
            System.out.println("[2] Weekly Sales");
            System.out.println("[3] Monthly Sales");
            System.out.println("[4] Total Completed Orders (All-time)");
            System.out.println("[5] Sales History (All-time)");
            System.out.println("[6] Back to Main Menu");
            System.out.println("================================");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            double totalSales = 0;
            int completedCount = 0;

            switch (choice) {
                case 1:
                    System.out.println("\nDAILY SALES");
                    for (int i = 0; i < orderIDs.length; i++) {
                        if (statuses[i].equals("Completed")) {
                            totalSales += totals[i];
                        }
                    }
                    System.out.println("Daily Sales: PHP " + totalSales);
                    System.out.println("Note: Sample data; date filtering is not yet implemented.");
                    break;

                case 2:
                    System.out.println("\nWEEKLY SALES");
                    for (int i = 0; i < orderIDs.length; i++) {
                        if (statuses[i].equals("Completed")) {
                            totalSales += totals[i];
                        }
                    }
                    System.out.println("Weekly Sales: PHP " + totalSales);
                    System.out.println("Note: Sample data; date filtering is not yet implemented.");
                    break;

                case 3:
                    System.out.println("\nMONTHLY SALES");
                    for (int i = 0; i < orderIDs.length; i++) {
                        if (statuses[i].equals("Completed")) {
                            totalSales += totals[i];
                        }
                    }
                    System.out.println("Monthly Sales: PHP " + totalSales);
                    System.out.println("Note: Sample data; date filtering is not yet implemented.");
                    break;

                case 4:
                    System.out.println("\nTOTAL COMPLETED ORDERS");
                    for (int i = 0; i < orderIDs.length; i++) {
                        if (statuses[i].equals("Completed")) {
                            completedCount++;
                        }
                    }
                    System.out.println("Completed Orders: " + completedCount);
                    break;

                case 5:
                    System.out.println("\nSALES HISTORY");
                    for (int i = 0; i < orderIDs.length; i++) {
                        if (statuses[i].equals("Completed")) {
                            System.out.println(orderIDs[i] + " - PHP " + totals[i]);
                            totalSales += totals[i];
                        }
                    }
                    System.out.println("Total Sales: PHP " + totalSales);
                    break;

                case 6:
                    System.out.println("Returning to Admin Dashboard...");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 6);
    }

    private static void openSection(String sectionName) {
        System.out.println("\nOpening " + sectionName + "...");
        System.out.println("This section still needs to be implemented.");
        pause();
    }

    private static void pause() {
        System.out.print("\nPress Enter to continue...");
        input.nextLine();
    }
}