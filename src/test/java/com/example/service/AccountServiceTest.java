package com.example.service;

import com.example.entity.Account;
import com.example.entity.Transaction;
import com.example.entity.TransactionType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AccountService
 */
@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public class AccountServiceTest {
    
    @Autowired
    private AccountService accountService;
    
    @Test
    public void testCreateAccount() {
        // Given
        String accountNumber = "TEST001";
        String accountHolderName = "Test User";
        BigDecimal initialBalance = new BigDecimal("1000.00");
        
        // When
        Account account = accountService.createAccount(accountNumber, accountHolderName, initialBalance);
        
        // Then
        assertNotNull(account);
        assertNotNull(account.getId());
        assertEquals(accountNumber, account.getAccountNumber());
        assertEquals(accountHolderName, account.getAccountHolderName());
        assertEquals(0, initialBalance.compareTo(account.getBalance()));
    }
    
    @Test
    public void testDeposit() {
        // Given
        Account account = accountService.createAccount("TEST002", "Test User 2", BigDecimal.ZERO);
        BigDecimal depositAmount = new BigDecimal("500.00");
        
        // When
        Account updatedAccount = accountService.deposit(account.getAccountNumber(), depositAmount, "Test deposit");
        
        // Then
        assertEquals(0, depositAmount.compareTo(updatedAccount.getBalance()));
    }
    
    @Test
    public void testWithdraw() {
        // Given
        Account account = accountService.createAccount("TEST003", "Test User 3", new BigDecimal("1000.00"));
        BigDecimal withdrawAmount = new BigDecimal("300.00");
        
        // When
        Account updatedAccount = accountService.withdraw(account.getAccountNumber(), withdrawAmount, "Test withdrawal");
        
        // Then
        BigDecimal expectedBalance = new BigDecimal("700.00");
        assertEquals(0, expectedBalance.compareTo(updatedAccount.getBalance()));
    }
    
    @Test
    public void testTransfer() {
        // Given
        Account fromAccount = accountService.createAccount("TEST004", "From User", new BigDecimal("1000.00"));
        Account toAccount = accountService.createAccount("TEST005", "To User", new BigDecimal("500.00"));
        BigDecimal transferAmount = new BigDecimal("200.00");
        
        // When
        accountService.transfer(fromAccount.getAccountNumber(), toAccount.getAccountNumber(), transferAmount, "Test transfer");
        
        // Then
        BigDecimal fromExpectedBalance = new BigDecimal("800.00");
        BigDecimal toExpectedBalance = new BigDecimal("700.00");
        
        assertEquals(0, fromExpectedBalance.compareTo(accountService.getAccountBalance(fromAccount.getAccountNumber())));
        assertEquals(0, toExpectedBalance.compareTo(accountService.getAccountBalance(toAccount.getAccountNumber())));
    }
    
    @Test
    public void testWithdrawInsufficientFunds() {
        // Given
        Account account = accountService.createAccount("TEST006", "Test User 6", new BigDecimal("100.00"));
        BigDecimal withdrawAmount = new BigDecimal("200.00");
        
        // When/Then - should throw exception
        assertThrows(IllegalArgumentException.class, () -> {
            accountService.withdraw(account.getAccountNumber(), withdrawAmount, "Test withdrawal");
        });
    }
    
    @Test
    public void testTransactionHistory() {
        // Given
        Account account = accountService.createAccount("TEST007", "Test User 7", new BigDecimal("1000.00"));
        
        // When
        accountService.deposit(account.getAccountNumber(), new BigDecimal("500.00"), "Deposit 1");
        accountService.withdraw(account.getAccountNumber(), new BigDecimal("200.00"), "Withdrawal 1");
        
        List<Transaction> history = accountService.getAccountHistory(account.getAccountNumber());
        
        // Then
        assertNotNull(history);
        assertTrue(history.size() >= 3); // Initial deposit + deposit + withdrawal
        
        // Check that we have different transaction types
        boolean hasDeposit = history.stream().anyMatch(t -> t.getTransactionType() == TransactionType.DEPOSIT);
        boolean hasWithdrawal = history.stream().anyMatch(t -> t.getTransactionType() == TransactionType.WITHDRAWAL);
        
        assertTrue(hasDeposit);
        assertTrue(hasWithdrawal);
    }
}