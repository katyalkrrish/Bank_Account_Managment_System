package com.example.service;

import com.example.entity.Account;
import com.example.entity.Transaction;
import com.example.entity.TransactionType;
import com.example.repository.AccountRepository;
import com.example.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AccountService {
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    public Account createAccount(String accountNumber, String accountHolderName, BigDecimal initialBalance) {
        return createAccount(accountNumber, accountHolderName, initialBalance, "Initial deposit");
    }
    
    public Account createAccount(String accountNumber, String accountHolderName, BigDecimal initialBalance, String description) {
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            throw new IllegalArgumentException("Account number already exists: " + accountNumber);
        }
        
        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }
        
        Account account = new Account(accountNumber, accountHolderName, initialBalance);
        Account savedAccount = accountRepository.save(account);
        
        // Create initial deposit transaction if balance > 0
        if (initialBalance.compareTo(BigDecimal.ZERO) > 0) {
            Transaction initialTransaction = new Transaction();
            initialTransaction.setToAccount(savedAccount);
            initialTransaction.setAmount(initialBalance);
            initialTransaction.setTransactionType(TransactionType.DEPOSIT);
            initialTransaction.setDescription(description != null && !description.trim().isEmpty() ? description : "Initial deposit");
            initialTransaction.setBalanceAfter(initialBalance);
            transactionRepository.save(initialTransaction);
        }
        
        return savedAccount;
    }
    
    // Overloaded method for web controller - auto-generates account number
    public Account createAccount(String accountHolderName, BigDecimal initialBalance) {
        String accountNumber = generateAccountNumber();
        return createAccount(accountNumber, accountHolderName, initialBalance);
    }
    
    // Overloaded method with custom description for initial deposit
    public Account createAccount(String accountHolderName, BigDecimal initialBalance, String description) {
        String accountNumber = generateAccountNumber();
        return createAccount(accountNumber, accountHolderName, initialBalance, description);
    }
    
    private String generateAccountNumber() {
        // Generate a unique 10-digit account number
        long timestamp = System.currentTimeMillis();
        return String.valueOf(timestamp).substring(3); // Take last 10 digits
    }
    
    public Optional<Account> findAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }
    
    public Optional<Account> findAccountById(Long id) {
        return accountRepository.findById(id);
    }
    
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
    
    public Account getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
    }
    
    public Account deposit(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);
        
        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setToAccount(updatedAccount);
        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.DEPOSIT);
        transaction.setDescription(description != null ? description : "Deposit");
        transaction.setBalanceAfter(newBalance);
        transactionRepository.save(transaction);
        
        return updatedAccount;
    }
    
    // Overloaded method for web controller
    public Account deposit(String accountNumber, BigDecimal amount) {
        return deposit(accountNumber, amount, "Web deposit");
    }
    
    public Account withdraw(String accountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance. Current balance: " + account.getBalance());
        }
        
        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        Account updatedAccount = accountRepository.save(account);
        
        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setFromAccount(updatedAccount);
        transaction.setAmount(amount);
        transaction.setTransactionType(TransactionType.WITHDRAWAL);
        transaction.setDescription(description != null ? description : "Withdrawal");
        transaction.setBalanceAfter(newBalance);
        transactionRepository.save(transaction);
        
        return updatedAccount;
    }
    
    // Overloaded method for web controller
    public Account withdraw(String accountNumber, BigDecimal amount) {
        return withdraw(accountNumber, amount, "Web withdrawal");
    }
    
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String description) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }
        
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        
        Account fromAccount = accountRepository.findByAccountNumber(fromAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("From account not found: " + fromAccountNumber));
        
        Account toAccount = accountRepository.findByAccountNumber(toAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("To account not found: " + toAccountNumber));
        
        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance in from account. Current balance: " + fromAccount.getBalance());
        }
        
        // Update balances
        BigDecimal fromNewBalance = fromAccount.getBalance().subtract(amount);
        BigDecimal toNewBalance = toAccount.getBalance().add(amount);
        
        fromAccount.setBalance(fromNewBalance);
        toAccount.setBalance(toNewBalance);
        
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
        
        // Create sender transaction (withdrawal)
        Transaction senderTransaction = new Transaction();
        senderTransaction.setFromAccount(fromAccount);
        senderTransaction.setTransactionType(TransactionType.WITHDRAWAL);
        senderTransaction.setAmount(amount);
        senderTransaction.setBalanceAfter(fromNewBalance);
        senderTransaction.setDescription("Transfer to Account: " + toAccountNumber);
        transactionRepository.save(senderTransaction);

        // Create receiver transaction (deposit)  
        Transaction receiverTransaction = new Transaction();
        receiverTransaction.setToAccount(toAccount);
        receiverTransaction.setTransactionType(TransactionType.DEPOSIT);
        receiverTransaction.setAmount(amount);
        receiverTransaction.setBalanceAfter(toNewBalance);
        receiverTransaction.setDescription("Transfer from Account: " + fromAccountNumber);
        transactionRepository.save(receiverTransaction);
    }
    
    // Overloaded method for web controller
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        transfer(fromAccountNumber, toAccountNumber, amount, "Web transfer");
    }
    
    public List<Transaction> getAccountHistory(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));

        return transactionRepository.findByAccount(account);
    }
    
    // Alias method for web controller
    public List<Transaction> getTransactionHistory(String accountNumber) {
        return getAccountHistory(accountNumber);
    }
    
    public BigDecimal getAccountBalance(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        
        return account.getBalance();
    }
    
    // Delete account
    public void deleteAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        
        // Check if account has any remaining balance
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalArgumentException("Cannot delete account with non-zero balance. Current balance: ₹" + account.getBalance());
        }
        
        // Delete all transactions associated with this account first
        List<Transaction> transactions = transactionRepository.findByAccount(account);
        if (!transactions.isEmpty()) {
            transactionRepository.deleteAll(transactions);
        }
        
        // Delete the account
        accountRepository.delete(account);
    }
}