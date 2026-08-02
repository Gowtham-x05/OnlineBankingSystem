package com.bank.menu;

import com.bank.database.DBConnection;
import com.bank.model.User;
import com.bank.service.AuthenticationService;

import java.util.Scanner;

/**
 * Entry-level Main Menu for Online Banking System application.
 */
public class MainMenu {

    private final AuthenticationService authService;
    private final Scanner scanner;

    public MainMenu() {
        this.authService = new AuthenticationService();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        printBanner();

        boolean running = true;
        while (running) {
            System.out.println("\n========================================================");
            System.out.println("               ONLINE BANKING SYSTEM                    ");
            System.out.println("========================================================");
            System.out.println(" 1. Customer Login");
            System.out.println(" 2. Customer Registration (New Account)");
            System.out.println(" 3. Admin Login");
            System.out.println(" 4. Test Database Connection Status");
            System.out.println(" 5. Exit Application");
            System.out.println("========================================================");
            System.out.print("Please enter your choice (1-5): ");

            String choice = scanner.nextLine().trim();
            System.out.println();

            try {
                switch (choice) {
                    case "1" -> handleCustomerLogin();
                    case "2" -> handleCustomerRegistration();
                    case "3" -> handleAdminLogin();
                    case "4" -> handleDbTest();
                    case "5" -> {
                        System.out.println("Thank you for using Online Banking System. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("❌ Invalid choice. Please enter a number between 1 and 5.");
                }
            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }

    private void handleCustomerLogin() {
        System.out.println("--- CUSTOMER LOGIN ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        try {
            User user = authService.authenticateUser(username, password);
            System.out.println("\n✅ Login Successful! Welcome back, " + user.getFullName() + ".");
            CustomerMenu customerMenu = new CustomerMenu(scanner);
            customerMenu.displayCustomerDashboard(user);
        } catch (Exception e) {
            System.out.println("❌ Login Failed: " + e.getMessage());
        }
    }

    private void handleCustomerRegistration() {
        System.out.println("--- NEW CUSTOMER REGISTRATION ---");
        
        System.out.print("Full Name: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Email Address: ");
        String email = scanner.nextLine().trim();

        System.out.print("Phone Number (10 digits): ");
        String phone = scanner.nextLine().trim();

        System.out.print("Address: ");
        String address = scanner.nextLine().trim();

        System.out.print("Choose Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Choose Password (Min 8 chars, 1 Uppercase, 1 Digit, 1 Special): ");
        String password = scanner.nextLine().trim();

        System.out.print("Account Type (SAVINGS / CHECKING): ");
        String accountType = scanner.nextLine().trim();
        if (accountType.isEmpty()) accountType = "SAVINGS";

        System.out.print("Initial Deposit Amount ($): ");
        String depositStr = scanner.nextLine().trim();
        double initialDeposit;
        try {
            initialDeposit = Double.parseDouble(depositStr);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid initial deposit amount.");
            return;
        }

        try {
            User newCustomer = authService.registerCustomer(fullName, email, phone, address,
                    username, password, accountType, initialDeposit);
            System.out.println("\n🎉 Account Created Successfully!");
            System.out.println("Welcome to Online Banking, " + newCustomer.getFullName() + "!");
            System.out.println("You can now log in using your credentials.");
        } catch (Exception e) {
            System.out.println("❌ Registration Failed: " + e.getMessage());
        }
    }

    private void handleAdminLogin() {
        System.out.println("--- ADMINISTRATOR LOGIN ---");
        System.out.print("Admin Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Admin Password: ");
        String password = scanner.nextLine().trim();

        try {
            if (authService.authenticateAdmin(username, password)) {
                System.out.println("\n✅ Admin Authentication Successful!");
                AdminMenu adminMenu = new AdminMenu(scanner);
                adminMenu.displayAdminDashboard();
            } else {
                System.out.println("❌ Invalid Admin Credentials.");
            }
        } catch (Exception e) {
            System.out.println("❌ Admin Login Error: " + e.getMessage());
        }
    }

    private void handleDbTest() {
        System.out.println("Testing Database Connection to: " + DBConnection.getDbUrl());
        boolean connected = DBConnection.testConnection();
        if (connected) {
            System.out.println("✅ Database connection established SUCCESSFULLY!");
        } else {
            System.out.println("❌ Database connection FAILED. Please make sure MySQL service is running and `sql/banking.sql` has been executed.");
        }
    }

    private void printBanner() {
        System.out.println("""
                *****************************************************************
                *                                                               *
                *               ONLINE BANKING SYSTEM (JAVA & JDBC)             *
                *                Portfolio Project for GenC / CS                *
                *                                                               *
                *****************************************************************
                """);
    }
}
