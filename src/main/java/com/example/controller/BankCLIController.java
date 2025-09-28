package com.example.controller;

import com.example.entity.Account;
import com.example.entity.Transaction;
import com.example.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

//@Component
public class BankCLIController implements CommandLineRunner {
    
    @Autowired
    private AccountService accountService;
    
    private Scanner scanner = new Scanner(System.in);
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Welcome to Bank Account Management System ===");
        System.out.println();
        
        while (true) {
            displayMenu();
            String choice = scanner.nextLine().trim();
            
            try {
                switch (choice) {
                    case "1" -> createAccount();
                    case "2" -> deposit();
                    case "3" -> withdraw();
                    case "4" -> transfer();
                    case "5" -> viewHistory();
                    case "6" -> checkBalance();
                    case "7" -> listAllAccounts();
                    case "8" -> {
                        System.out.println("Thank you for using Bank Account Management System. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
            
            System.out.println();
        }
    }
    
    private void displayMenu() {
        System.out.println("=== Bank Account Management System ===");
        System.out.println("1. Create Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Transfer");
        System.out.println("5. View Transaction History");
        System.out.println("6. Check Balance");
        System.out.println("7. List All Accounts");
        System.out.println("8. Exit");
        System.out.print("Enter your choice: ");
    }
    
    private void createAccount() {
        System.out.println("\n=== Create New Account ===");
        
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim();
        
        System.out.print("Enter account holder name: ");
        String accountHolderName = scanner.nextLine().trim();
        
        System.out.print("Enter initial balance: ");
        String balanceStr = scanner.nextLine().trim();
        BigDecimal initialBalance = new BigDecimal(balanceStr);
        
        Account account = accountService.createAccount(accountNumber, accountHolderName, initialBalance);
        System.out.println("Account created successfully!");
        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println("Account Holder: " + account.getAccountHolderName());
        System.out.println("Initial Balance: $" + account.getBalance());
    }
    
    private void deposit() {
        System.out.println("\n=== Deposit Money ===");
        
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim();
        
        System.out.print("Enter deposit amount: ");
        String amountStr = scanner.nextLine().trim();
        BigDecimal amount = new BigDecimal(amountStr);
        
        System.out.print("Enter description (optional): ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) {
            description = null;
        }
        
        Account account = accountService.deposit(accountNumber, amount, description);
        System.out.println("Deposit successful!");
        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println("Deposited Amount: $" + amount);
        System.out.println("New Balance: $" + account.getBalance());
    }
    
    private void withdraw() {
        System.out.println("\n=== Withdraw Money ===");
        
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim();
        
        System.out.print("Enter withdrawal amount: ");
        String amountStr = scanner.nextLine().trim();
        BigDecimal amount = new BigDecimal(amountStr);
        
        System.out.print("Enter description (optional): ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) {
            description = null;
        }
        
        Account account = accountService.withdraw(accountNumber, amount, description);
        System.out.println("Withdrawal successful!");
        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println("Withdrawn Amount: $" + amount);
        System.out.println("New Balance: $" + account.getBalance());
    }
    
    private void transfer() {
        System.out.println("\n=== Transfer Money ===");
        
        System.out.print("Enter from account number: ");
        String fromAccountNumber = scanner.nextLine().trim();
        
        System.out.print("Enter to account number: ");
        String toAccountNumber = scanner.nextLine().trim();
        
        System.out.print("Enter transfer amount: ");
        String amountStr = scanner.nextLine().trim();
        BigDecimal amount = new BigDecimal(amountStr);
        
        System.out.print("Enter description (optional): ");
        String description = scanner.nextLine().trim();
        if (description.isEmpty()) {
            description = null;
        }
        
        accountService.transfer(fromAccountNumber, toAccountNumber, amount, description);
        System.out.println("Transfer successful!");
        System.out.println("From Account: " + fromAccountNumber);
        System.out.println("To Account: " + toAccountNumber);
        System.out.println("Transfer Amount: $" + amount);
        
        // Display updated balances
        BigDecimal fromBalance = accountService.getAccountBalance(fromAccountNumber);
        BigDecimal toBalance = accountService.getAccountBalance(toAccountNumber);
        System.out.println("From Account New Balance: $" + fromBalance);
        System.out.println("To Account New Balance: $" + toBalance);
    }
    
    private void viewHistory() {
        System.out.println("\n=== Transaction History ===");
        
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim();
        
        List<Transaction> transactions = accountService.getAccountHistory(accountNumber);
        
        if (transactions.isEmpty()) {
            System.out.println("No transactions found for account: " + accountNumber);
            return;
        }
        
        System.out.println("\nTransaction History for Account: " + accountNumber);
        System.out.println("=" .repeat(80));
        System.out.printf("%-5s %-12s %-10s %-15s %-20s %-15s%n", 
                "ID", "Date", "Type", "Amount", "Description", "Balance After");
        System.out.println("-".repeat(80));
        
        for (Transaction transaction : transactions) {
            String dateStr = transaction.getTransactionDate().format(dateFormatter);
            String amountStr = "$" + transaction.getAmount();
            String balanceAfterStr = "$" + transaction.getBalanceAfter();
            String description = transaction.getDescription() != null ? transaction.getDescription() : "";
            
            System.out.printf("%-5d %-12s %-10s %-15s %-20s %-15s%n",
                    transaction.getId(),
                    dateStr.substring(0, 16), // Show only date and hour:minute
                    transaction.getTransactionType(),
                    amountStr,
                    description.length() > 20 ? description.substring(0, 17) + "..." : description,
                    balanceAfterStr);
        }
    }
    
    private void checkBalance() {
        System.out.println("\n=== Check Balance ===");
        
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim();
        
        BigDecimal balance = accountService.getAccountBalance(accountNumber);
        System.out.println("Account Number: " + accountNumber);
        System.out.println("Current Balance: $" + balance);
    }
    
    private void listAllAccounts() {
        System.out.println("\n=== All Accounts ===");
        
        List<Account> accounts = accountService.getAllAccounts();
        
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        
        System.out.println("=" .repeat(70));
        System.out.printf("%-15s %-25s %-15s %-15s%n", 
                "Account Number", "Account Holder", "Balance", "Created Date");
        System.out.println("-".repeat(70));
        
        for (Account account : accounts) {
            String createdDate = account.getCreatedAt().format(dateFormatter);
            System.out.printf("%-15s %-25s %-15s %-15s%n",
                    account.getAccountNumber(),
                    account.getAccountHolderName().length() > 25 ? 
                        account.getAccountHolderName().substring(0, 22) + "..." : 
                        account.getAccountHolderName(),
                    "$" + account.getBalance(),
                    createdDate.substring(0, 10)); // Show only date
        }
    }
}