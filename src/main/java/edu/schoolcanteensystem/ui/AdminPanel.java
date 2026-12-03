package edu.schoolcanteensystem.ui;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class AdminPanel {
    static Scanner input = new Scanner(System.in);

    // ANSI colors and Scanner
    static String reset = "\u001B[0m";
    static String cyan = "\u001B[36m";
    static String yellow = "\u001B[33m";
    static String red = "\u001B[31m";

    public static void showDashboard() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("MMMM d, yyyy | hh:mm a");

        String currentDateTime = LocalDateTime.now().format(formatter);

        System.out.println(yellow + "\n========================================");
        System.out.println("             ADMIN DASHBOARD");
        System.out.println("========================================");
        System.out.println("Total Products        : 0");
        System.out.println("Total Available Stock : 0");
        System.out.println("Low-Stock Items       : 0");
        System.out.println("Total Sales           : PHP 0");
        System.out.println("Date and Time         : " + currentDateTime);
        System.out.println("========================================");
    }

    public static void showAdminMainMenu() {

        boolean running = true;

        while (running) {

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
                    AdminMenuMethods.productManagmentMenu(input);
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