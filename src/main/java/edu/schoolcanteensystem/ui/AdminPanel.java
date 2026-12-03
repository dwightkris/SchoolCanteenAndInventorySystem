package edu.schoolcanteensystem.ui;

import java.util.Scanner;

public class AdminPanel {

    // ANSI colors
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";

    public static void displayMenu(Scanner sc) {

        boolean running = true;

        while (running) {

            System.out.println(CYAN + "==================================");
            System.out.println("       ADMINISTRATOR PANEL");
            System.out.println("==================================" + RESET);

            System.out.println(YELLOW + " [1] PRODUCT MANAGEMENT");
            System.out.println(" [2] PRODUCT VARIANT MANAGEMENT");
            System.out.println(" [3] INVENTORY MANAGEMENT");
            System.out.println(" [4] ORDER MANAGEMENT");
            System.out.println(" [5] SALES REPORTS");
            System.out.println(" [0] BACK TO CUSTOMER MENU" + RESET);

            System.out.println("----------------------------------");
            System.out.print(" Enter your choice: ");

            String choice = sc.nextLine().trim();

            switch (choice) {

                case "1":
                    System.out.println(GREEN + "\nOpening Product Management..." + RESET);
                    // ProductMenu.displayMenu(sc);
                    break;

                case "2":
                    System.out.println(GREEN + "\nOpening Product Variant Management..." + RESET);
                    // ProductVariantMenu.displayMenu(sc);
                    break;

                case "3":
                    System.out.println(GREEN + "\nOpening Inventory Management..." + RESET);
                    // InventoryMenu.displayMenu(sc);
                    break;

                case "4":
                    System.out.println(GREEN + "\nOpening Order Management..." + RESET);
                    // OrderMenu.displayMenu(sc);
                    break;

                case "5":
                    System.out.println(GREEN + "\nOpening Reports..." + RESET);
                    // ReportMenu.displayMenu(sc);
                    break;

                case "0":
                    System.out.println(GREEN + "\nReturning to Customer Menu..." + RESET);
                    running = false;
                    break;

                default:
                    System.out.println(RED + "\nInvalid choice! Please try again." + RESET);
                    break;
            }

            System.out.println();
        }
    }
}