package com.bank.menu;

import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.AdminService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Console Menu interface for Bank Administrators.
 */
public class AdminMenu {

    private final AdminService adminService;
    private final Scanner scanner;

    public AdminMenu(Scanner scanner) {
        this.adminService = new AdminService();
        this.scanner = scanner;
    }

    public void displayAdminDashboard() {
        boolean exit = false;
        while (!exit) {
            System.out.println("\n========================================================");
            System.out.println("              ADMINISTRATOR BANKING CONTROL             ");
            System.out.println("========================================================");
            System.out.println(" 1. View All Customers");
            System.out.println(" 2. Search Customer");
            System.out.println(" 3. Delete Customer Account");
            System.out.println(" 4. View System-Wide Transactions");
            System.out.println(" 5. View Total Bank Vault Balance");
            System.out.println(" 6. Logout Admin");
            System.out.println("========================================================");
            System.out.print("Select Admin Option (1-6): ");

            String choiceStr = scanner.nextLine().trim();
            System.out.println();

            try {
                switch (choiceStr) {
                    case "1" -> handleViewAllCustomers();
                    case "2" -> handleSearchCustomer();
                    case "3" -> handleDeleteCustomer();
                    case "4" -> handleViewAllTransactions();
                    case "5" -> handleViewTotalBalance();
                    case "6" -> {
                        System.out.println("Logging out of Administrator Control... Goodbye!");
                        exit = true;
                    }
                    default -> System.out.println("❌ Invalid choice. Please select between 1 and 6.");
                }
            } catch (Exception e) {
                System.out.println("❌ Admin Operation Error: " + e.getMessage());
            }
        }
    }

    private void handleViewAllCustomers() throws SQLException {
        List<User> customers = adminService.getAllCustomers();
        renderCustomerTable(customers, "ALL REGISTERED CUSTOMERS");
    }

    private void handleSearchCustomer() throws SQLException {
        System.out.print("Enter Search Keyword (Name, Username, or Email): ");
        String keyword = scanner.nextLine().trim();
        List<User> results = adminService.searchCustomers(keyword);
        renderCustomerTable(results, "SEARCH RESULTS FOR: '" + keyword + "'");
    }

    private void renderCustomerTable(List<User> customers, String header) {
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.println("                                " + header);
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-20s | %-25s | %-12s | %-12s | %-8s%n",
                "ID", "Full Name", "Email", "Phone", "Username", "Status");
        System.out.println("----------------------------------------------------------------------------------------------------");

        if (customers.isEmpty()) {
            System.out.println(" No customer records found.");
        } else {
            for (User u : customers) {
                System.out.printf("%-6d | %-20s | %-25s | %-12s | %-12s | %-8s%n",
                        u.getUserId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getUsername(), u.getStatus());
            }
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
    }

    private void handleDeleteCustomer() throws SQLException {
        System.out.print("Enter User ID of Customer to Delete: ");
        String idStr = scanner.nextLine().trim();
        int userId;
        try {
            userId = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid User ID format.");
            return;
        }

        System.out.print("⚠️ ARE YOU SURE you want to delete Customer ID " + userId + "? (type 'YES' to confirm): ");
        String confirm = scanner.nextLine().trim();

        if ("YES".equalsIgnoreCase(confirm)) {
            if (adminService.deleteCustomer(userId)) {
                System.out.println("✅ Customer account ID " + userId + " and associated bank accounts deleted successfully!");
            } else {
                System.out.println("❌ Failed to delete customer.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    private void handleViewAllTransactions() throws SQLException {
        List<Transaction> transactions = adminService.getAllTransactions();
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.println("                                SYSTEM-WIDE AUDIT TRANSACTIONS                                     ");
        System.out.println("----------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-15s | %-10s | %-10s | %-12s | %-20s%n",
                "ID", "Reference", "Type", "Amount ($)", "Timestamp", "Description");
        System.out.println("----------------------------------------------------------------------------------------------------");

        if (transactions.isEmpty()) {
            System.out.println(" No transactions recorded in the bank system.");
        } else {
            for (Transaction tx : transactions) {
                System.out.printf("%-6d | %-15s | %-10s | $%9.2f | %-12s | %-20s%n",
                        tx.getTransactionId(),
                        tx.getTransactionRef(),
                        tx.getTransactionType(),
                        tx.getAmount(),
                        tx.getTimestamp().toString().substring(0, 16),
                        tx.getDescription());
            }
        }
        System.out.println("----------------------------------------------------------------------------------------------------");
    }

    private void handleViewTotalBalance() throws SQLException {
        double totalVault = adminService.getTotalBankBalance();
        System.out.println("========================================================");
        System.out.printf("  TOTAL BANK VAULT DEPOSITS: $%,.2f%n", totalVault);
        System.out.println("========================================================");
    }
}
