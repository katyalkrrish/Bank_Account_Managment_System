package com.example.controller;

import com.example.entity.Account;
import com.example.entity.Transaction;
import com.example.entity.TransactionType;
import com.example.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class BankWebController {

    @Autowired
    private AccountService accountService;

    // Home page - Dashboard
    @GetMapping("/")
    public String dashboard(Model model) {
        List<Account> accounts = accountService.getAllAccounts();
        model.addAttribute("accounts", accounts);
        model.addAttribute("totalAccounts", accounts.size());
        
        // Calculate total balance
        BigDecimal totalBalance = accounts.stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("totalBalance", totalBalance);
        
        return "dashboard";
    }

    // Show create account form
    @GetMapping("/create-account")
    public String showCreateAccountForm(Model model) {
        model.addAttribute("account", new Account());
        return "create-account";
    }

    // Process create account form
    @PostMapping("/create-account")
    public String createAccount(@ModelAttribute("account") Account account, 
                              @RequestParam(name = "description", required = false) String description,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        // Validate input
        if (account.getAccountHolderName() == null || account.getAccountHolderName().trim().isEmpty()) {
            model.addAttribute("errorMessage", "Account holder name is required");
            return "create-account";
        }
        
        if (account.getInitialBalance() == null || account.getInitialBalance().compareTo(BigDecimal.ZERO) < 0) {
            model.addAttribute("errorMessage", "Initial balance must be zero or greater");
            return "create-account";
        }
        
        try {
            System.out.println("Creating account for: " + account.getAccountHolderName() + 
                             " with balance: " + account.getInitialBalance());
            
            // Use the description if provided, otherwise use a default message
            String transactionDescription = (description != null && !description.trim().isEmpty()) 
                ? description.trim() 
                : "Initial deposit - Account opening";
            
            Account createdAccount = accountService.createAccount(
                account.getAccountHolderName(), 
                account.getInitialBalance(),
                transactionDescription
            );
            
            System.out.println("Account created successfully: " + createdAccount.getAccountNumber());
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Account created successfully! Account Number: " + createdAccount.getAccountNumber());
            
            System.out.println("Redirecting to dashboard...");
            return "redirect:/";
        } catch (Exception e) {
            System.out.println("Error creating account: " + e.getMessage());
            model.addAttribute("errorMessage", "Error creating account: " + e.getMessage());
            return "create-account";
        }
    }

    // Show account details
    @GetMapping("/account/{accountNumber}")
    public String showAccountDetails(@PathVariable("accountNumber") String accountNumber, Model model) {
        try {
            Account account = accountService.getAccountByNumber(accountNumber);
            List<Transaction> transactions = accountService.getTransactionHistory(accountNumber);
            
            // Calculate transaction summaries
            BigDecimal totalDeposits = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.DEPOSIT)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
            BigDecimal totalWithdrawals = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.WITHDRAWAL)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
            BigDecimal totalTransfers = transactions.stream()
                .filter(t -> t.getTransactionType() == TransactionType.TRANSFER)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            model.addAttribute("account", account);
            model.addAttribute("transactions", transactions);
            model.addAttribute("totalDeposits", totalDeposits);
            model.addAttribute("totalWithdrawals", totalWithdrawals);
            model.addAttribute("totalTransfers", totalTransfers);
            return "account-details";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Account not found: " + e.getMessage());
            return "redirect:/";
        }
    }

    // Show deposit form
    @GetMapping("/deposit/{accountNumber}")
    public String showDepositForm(@PathVariable("accountNumber") String accountNumber, Model model) {
        try {
            Account account = accountService.getAccountByNumber(accountNumber);
            model.addAttribute("account", account);
            return "deposit";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Account not found: " + e.getMessage());
            return "redirect:/";
        }
    }

    // Process deposit
    @PostMapping("/deposit/{accountNumber}")
    public String processDeposit(@PathVariable("accountNumber") String accountNumber,
                               @RequestParam("amount") BigDecimal amount,
                               RedirectAttributes redirectAttributes) {
        try {
            accountService.deposit(accountNumber, amount);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Deposit successful! Amount: $" + amount);
            return "redirect:/account/" + accountNumber;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Deposit failed: " + e.getMessage());
            return "redirect:/deposit/" + accountNumber;
        }
    }

    // Show withdraw form
    @GetMapping("/withdraw/{accountNumber}")
    public String showWithdrawForm(@PathVariable("accountNumber") String accountNumber, Model model) {
        try {
            Account account = accountService.getAccountByNumber(accountNumber);
            model.addAttribute("account", account);
            return "withdraw";
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Account not found: " + e.getMessage());
            return "redirect:/";
        }
    }

    // Process withdraw
    @PostMapping("/withdraw/{accountNumber}")
    public String processWithdraw(@PathVariable("accountNumber") String accountNumber,
                                @RequestParam("amount") BigDecimal amount,
                                RedirectAttributes redirectAttributes) {
        try {
            accountService.withdraw(accountNumber, amount);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Withdrawal successful! Amount: $" + amount);
            return "redirect:/account/" + accountNumber;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Withdrawal failed: " + e.getMessage());
            return "redirect:/withdraw/" + accountNumber;
        }
    }

    // Show transfer form
    @GetMapping("/transfer")
    public String showTransferForm(Model model) {
        List<Account> accounts = accountService.getAllAccounts();
        model.addAttribute("accounts", accounts);
        return "transfer";
    }

    // Process transfer
    @PostMapping("/transfer")
    public String processTransfer(@RequestParam("fromAccountNumber") String fromAccountNumber,
                                @RequestParam("toAccountNumber") String toAccountNumber,
                                @RequestParam("amount") BigDecimal amount,
                                RedirectAttributes redirectAttributes) {
        try {
            accountService.transfer(fromAccountNumber, toAccountNumber, amount);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Transfer successful! Amount: ₹" + amount + " from " + fromAccountNumber + " to " + toAccountNumber);
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Transfer failed: " + e.getMessage());
            return "redirect:/transfer";
        }
    }

    // Show all accounts
    @GetMapping("/accounts")
    public String showAllAccounts(Model model) {
        List<Account> accounts = accountService.getAllAccounts();
        model.addAttribute("accounts", accounts);
        
        // Calculate total balance
        BigDecimal totalBalance = accounts.stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("totalBalance", totalBalance);
        
        // Calculate average balance
        double averageBalance = accounts.stream()
            .mapToDouble(a -> a.getBalance().doubleValue())
            .average()
            .orElse(0.0);
        model.addAttribute("averageBalance", BigDecimal.valueOf(averageBalance));
        
        return "accounts";
    }
    
    // Delete account
    @PostMapping("/delete-account/{accountNumber}")
    public String deleteAccount(@PathVariable("accountNumber") String accountNumber,
                               RedirectAttributes redirectAttributes) {
        try {
            accountService.deleteAccount(accountNumber);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Account " + accountNumber + " has been successfully deleted.");
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Failed to delete account: " + e.getMessage());
            return "redirect:/account/" + accountNumber;
        }
    }
}