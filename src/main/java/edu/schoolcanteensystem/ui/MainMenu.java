package edu.schoolcanteensystem.ui;

import java.util.*;

public class MainMenu {
    public static void displayMenu() {

        Scanner sc = new Scanner(System.in);

        String reset = "\u001B[0m";
        String cyan = "\u001B[36m";
        String yellow = "\u001B[33m";
        String green = "\u001B[32m";
        String red = "\u001B[31m";

        System.out.println(cyan + "==================================");
        System.out.println("       SCHOOL CANTEEN MENU");
        System.out.println("==================================" + reset);

        System.out.println(yellow + " [1] MAIN COURSE");
        System.out.println(" [2] DRINKS");
        System.out.println(" [3] SNACKS" + reset);

        System.out.println("----------------------------------");
        System.out.print(" Enter your choice: ");
        String choice = sc.nextLine();

        switch (choice) {
            case "1":
                System.out.println(green + "\n========== MAIN COURSE ==========" + reset);
                System.out.printf(" %-18s PHP %6.2f%n", "Adobo", 70.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Burger Steak", 50.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Sinigang", 45.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Tinola", 50.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Fried Chicken", 85.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Bopis", 45.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Giniling", 45.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Longganisa", 45.00);
                break;

            case "2":
                System.out.println(green + "\n============= DRINKS ============" + reset);
                System.out.printf(" %-18s PHP %6.2f%n", "Water", 15.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Jungle Juice", 35.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Coffee", 25.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Milo", 25.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Milk Tea", 35.00);
                break;

            case "3":
                System.out.println(green + "\n============= SNACKS ============" + reset);
                System.out.printf(" %-18s PHP %6.2f%n", "Siopao", 35.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Siomai", 10.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Oreo", 10.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Potato Chips", 15.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Choco Knots", 10.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Hansel", 10.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Piattos", 20.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Cheezy", 10.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Mang Juan", 10.00);
                System.out.printf(" %-18s PHP %6.2f%n", "Fudgee Bar", 10.00);
                break;
            case "/adminaccess":
                System.out.println(red + "Administrator Page");
                System.out.println("Please enter your username: ");
                String username = sc.nextLine();
                System.out.println("Please enter your password: ");
                String password = sc.nextLine();


            default:
                System.out.println(red + "\nInvalid choice! Please try again." + reset);
                break;
        }


        System.out.println("\n==================================");
        System.out.println("     THANK YOU FOR VISITING!");
        System.out.println("==================================" + reset);

        sc.close();
    }
}

