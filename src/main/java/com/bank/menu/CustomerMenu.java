package com.bank.menu;

import com.bank.model.Account;
import com.bank.model.Transaction;
import com.bank.model.User;
import com.bank.service.UserService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Console Menu interface for Logged-In Customers.
 */
public class CustomerMenu {

    private final UserService userService;
    private final Scanner scanner;

    public CustomerMenu(Scanner scanner) {
        this.userService = new UserService();
        this.scanner = scanner;
    }

    public void displayCustomerDashboard(User sessionUser) {
        boolean exit = false;
        while (!exit) {
            System.out.println("\n========================================================");
            System.out.println("              CUSTOMER BANKING DASHBOARD                ");
            System.out.println("========================================================");
            System.out.println(" Welcome, " + sessionUser.getFullName() + " [ID: " + sessionUser.getUserId() + "]");
            System.out.println("--------------------------------------------------------");
            System.out.println(" 1. View My Profile");
            System.out.println(" 2. Update Profile");
            System.out.println(" 3. Check Account Balance");
            System.out.println(" 4. Deposit Money");
            System.out.println(" 5. Withdraw Money");
            System.out.println(" 6. Transfer Money");
            System.out.println(" 7. View Transaction History");
            System.out.println(" 8. Change Password");
            System.out.println(" 9. Logout");
            System.out.println("========================================================");
            System.out.print("Select an option (1-9): ");

            String choiceStr = scanner.nextLine().trim();
            System.out.println();

            try {
                switch (choiceStr) {
                    case "1" -> handleViewProfile(sessionUser);
                    case "2" -> handleUpdateProfile(sessionUser);
                    case "3" -> handleCheckBalance(sessionUser);
                    case "4" -> handleDeposit(sessionUser);
                    case "5" -> handleWithdraw(sessionUser);
                    case "6" -> handleTransfer(sessionUser);
                    case "7" -> handleTransactionHistory(sessionUser);
                    case "8" -> handleChangePassword(sessionUser);
                    case "9" -> {
                        System.out.println("Logging out of Customer Dashboard... Goodbye!");
                        exit = true;
                    }
                    default -> System.out.println("❌ Invalid choice. Please select an option between 1 and 9.");
                }
            } catch (Exception e) {
                System.out.println("❌ Operation Failed: " + e.getMessage());
            }
        }
    }

    private void handleViewProfile(User user) throws SQLException {
        User freshUser = userService.getProfile(user.getUserId());
        Account account = userService.getAccountDetails(user.getUserId());

        System.out.println("--------------------------------------------------------");
        System.out.println("                    CUSTOMER PROFILE                    ");
        System.out.println("--------------------------------------------------------");
        System.out.println(" User ID:        " + freshUser.getUserId());
        System.out.println(" Full Name:      " + freshUser.getFullName());
        System.out.println(" Email Address:  " + freshUser.getEmail());
        System.out.println(" Phone Number:   " + freshUser.getPhone());
        System.out.println(" Address:        " + freshUser.getAddress());
        System.out.println(" Username:       " + freshUser.getUsername());
        System.out.println(" Account Status: " + freshUser.getStatus());
        if (account != null) {
            System.out.println(" Account Number: " + account.getAccountNumber());
            System.out.println(" Account Type:   " + account.getAccountType());
            System.out.printf(" Current Balance: $%.2f%n", account.getBalance());
        }
        System.out.println("--------------------------------------------------------");
    }

    private void handleUpdateProfile(User user) throws SQLException {
        System.out.println("--- Update Profile Information ---");
        System.out.print("Enter New Full Name (Press Enter to keep current: " + user.getFullName() + "): ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = user.getFullName();

        System.out.print("Enter New Email (Press Enter to keep current: " + user.getEmail() + "): ");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) email = user.getEmail();

        System.out.print("Enter New Phone (Press Enter to keep current: " + user.getPhone() + "): ");
        String phone = scanner.nextLine().trim();
        if (phone.isEmpty()) phone = user.getPhone();

        System.out.print("Enter New Address (Press Enter to keep current: " + user.getAddress() + "): ");
        String address = scanner.nextLine().trim();
        if (address.isEmpty()) address = user.getAddress();

        user.setFullName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setAddress(address);

        if (userService.updateProfile(user)) {
            System.out.println("✅ Profile updated successfully!");
        } else {
            System.out.println("❌ Profile update failed.");
        }
    }

    private void handleCheckBalance(User user) throws SQLException {
        Account account = userService.getAccountDetails(user.getUserId());
        if (account != null) {
            System.out.println("--------------------------------------------------------");
            System.out.println(" Account Number: " + account.getAccountNumber());
            System.out.printf(" Available Balance: $%.2f%n", account.getBalance());
            System.out.println("--------------------------------------------------------");
        }
    }

    private void handleDeposit(User user) throws SQLException {
        System.out.print("Enter Amount to Deposit ($): ");
        String amountStr = scanner.nextLine().trim();
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input! Please enter a numeric amount.");
            return;
        }

        if (userService.deposit(user.getUserId(), amount)) {
            System.out.printf("✅ Deposit of $%.2f completed successfully!%n", amount);
            handleCheckBalance(user);
        }
    }

    private void handleWithdraw(User user) throws SQLException {
        System.out.print("Enter Amount to Withdraw ($): ");
        String amountStr = scanner.nextLine().trim();
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input! Please enter a numeric amount.");
            return;
        }

        if (userService.withdraw(user.getUserId(), amount)) {
            System.out.printf("✅ Withdrawal of $%.2f completed successfully!%n", amount);
            handleCheckBalance(user);
        }
    }

    private void handleTransfer(User user) throws SQLException {
        System.out.println("--- Initiate Fund Transfer ---");
        System.out.print("Enter Recipient's 12-digit Account Number: ");
        String targetAcc = scanner.nextLine().trim();

        System.out.print("Enter Transfer Amount ($): ");
        String amountStr = scanner.nextLine().trim();
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid numeric amount.");
            return;
        }

        System.out.print("Enter Remarks/Note (Optional): ");
        String note = scanner.nextLine().trim();

        if (userService.transferMoney(user.getUserId(), targetAcc, amount, note)) {
            System.out.printf("✅ Successfully transferred $%.2f to Account %s!%n", amount, targetAcc);
            handleCheckBalance(user);
        }
    }

    private void handleTransactionHistory(User user) throws SQLException {
        List<Transaction> transactions = userService.getTransactionHistory(user.getUserId());
        System.out.println("-----------------------------------------------------------------------------------------------");
        System.out.println("                                     TRANSACTION HISTORY                                       ");
        System.out.println("-----------------------------------------------------------------------------------------------");
        System.out.printf("%-16s | %-12s | %-10s | %-12s | %-20s | %-20s%n",
                "Reference", "Type", "Amount ($)", "Timestamp", "Description", "Details");
        System.out.println("-----------------------------------------------------------------------------------------------");

        if (transactions.isEmpty()) {
            System.out.println(" No financial transactions logged yet.");
        } else {
            for (Transaction tx : transactions) {
                System.out.printf("%-16s | %-12s | $%9.2f | %-12s | %-20s | SenderAcc:%s ReceiverAcc:%s%n",
                        tx.getTransactionRef(),
                        tx.getTransactionType(),
                        tx.getAmount(),
                        tx.getTimestamp().toString().substring(0, 16),
                        tx.getDescription(),
                        tx.getSenderAccountId() == null ? "N/A" : tx.getSenderAccountId(),
                        tx.getReceiverAccountId() == null ? "N/A" : tx.getReceiverAccountId());
            }
        }
        System.out.println("-----------------------------------------------------------------------------------------------");
    }

    private void handleChangePassword(User user) throws SQLException {
        System.out.print("Enter Current Password: ");
        String oldPass = scanner.nextLine().trim();

        System.out.print("Enter New Password: ");
        String newPass = scanner.nextLine().trim();

        if (userService.changePassword(user.getUserId(), oldPass, newPass)) {
            System.out.println("✅ Password changed successfully!");
        }
    }
}
