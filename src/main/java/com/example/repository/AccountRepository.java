package com.example.repository;

import com.example.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    /**
     * Find account by account number
     */
    Optional<Account> findByAccountNumber(String accountNumber);
    
    /**
     * Find accounts by account holder name (case-insensitive)
     */
    @Query("SELECT a FROM Account a WHERE LOWER(a.accountHolderName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Account> findByAccountHolderNameContainingIgnoreCase(@Param("name") String name);
    
    /**
     * Find accounts with balance greater than specified amount
     */
    List<Account> findByBalanceGreaterThan(BigDecimal amount);
    
    /**
     * Find accounts with balance less than specified amount
     */
    List<Account> findByBalanceLessThan(BigDecimal amount);
    
    /**
     * Check if account number exists
     */
    boolean existsByAccountNumber(String accountNumber);
    
    /**
     * Get total balance across all accounts
     */
    @Query("SELECT COALESCE(SUM(a.balance), 0) FROM Account a")
    BigDecimal getTotalBalance();
    
    /**
     * Count accounts by account holder name
     */
    long countByAccountHolderName(String accountHolderName);
}