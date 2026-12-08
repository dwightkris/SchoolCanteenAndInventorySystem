package edu.schoolcanteensystem.ui;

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

            System.out.println(yellow + " [1] MAIN COURSE");
            System.out.println(" [2] DRINKS");
            System.out.println(" [3] SNACKS");
            System.out.println(" [0] EXIT");

            System.out.println("----------------------------------");
            System.out.print(" Enter your choice: ");
            String choice = input.nextLine();

            switch (choice) {

                case "1": {
                    System.out.println(green + "\n Opening Main Course Menu..." + reset);
                    //customer menu
                    break;
                }
                case "2": {
                    System.out.println(cyan + "\n Opening Drinks Menu..." + reset);
                    //drinks menu
                    break;
                }
                case "3": {
                    System.out.println(yellow + "\n Opening Snacks Menu..." + reset);
                    //snacks menu
                    break;
                }
                case "0": {
                    System.out.println("\n==================================");
                    System.out.println("     THANK YOU FOR VISITING!");
                    System.out.println("==================================" + reset);
                    running = false;
                    break;
                }
                case "/adminaccess123": {
                    AdminPanel.showDashboard();
                    AdminPanel.showAdminMainMenu(input);
                    break;
                }
                default: {
                    System.out.println("Invalid choice. Please try again.");
                    break;
                }
            }
        }
    }
}


