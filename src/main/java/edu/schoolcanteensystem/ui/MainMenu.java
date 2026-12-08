package edu.schoolcanteensystem.ui;

import edu.schoolcanteensystem.models.Product;

import java.util.*;

public class MainMenu {

    static Scanner input = new Scanner(System.in);

    static String reset = "\u001B[0m";
    static String cyan = "\u001B[36m";
    static String yellow = "\u001B[33m";
    static String green = "\u001B[32m";
    static String red = "\u001B[31m";

    public static void displayMenu() {
        boolean running = true;

        while (running) {
            System.out.println(cyan + "==================================");
            System.out.println("       SCHOOL CANTEEN MENU");
            System.out.println("==================================" + reset);

            //Every product (and its variants) is read from product.csv, so nothing is hardcoded
            List<Product> menu = CustomerMenu.getMenuProducts();
            System.out.print(yellow);
            CustomerMenu.printMenu(menu);

            System.out.println("\n----------------------------------");
            System.out.println(" Type an item number to add it to your cart");
            System.out.println(" [C] VIEW CART / PLACE ORDER (" + CustomerMenu.getCartItemCount() + " items)");
            System.out.println(" [0] EXIT" + reset);
            System.out.print(" Enter your choice: ");
            String choice = input.nextLine().trim();

            if (choice.equals("0")) {
                System.out.println("\n==================================");
                System.out.println("     THANK YOU FOR VISITING!");
                System.out.println("==================================" + reset);
                running = false;
            } else if (choice.equals("/adminaccess123")) {
                AdminPanel.showDashboard();
                AdminPanel.showAdminMainMenu(input);
            } else if (choice.equalsIgnoreCase("C")) {
                CustomerMenu.checkout(input);
            } else {
                int number = -1;

                try {
                    number = Integer.parseInt(choice);
                } catch (NumberFormatException e) {
                    //Not a number, so it is handled as an invalid choice below
                }

                if (number >= 1 && number <= menu.size()) {
                    CustomerMenu.addProductToCart(input, menu.get(number - 1));
                } else {
                    System.out.println("Invalid choice. Please try again.");
                }
            }
        }
    }
}