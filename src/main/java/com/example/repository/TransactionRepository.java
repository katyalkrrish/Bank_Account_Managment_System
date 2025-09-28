package com.example.repository;

import com.example.entity.Account;
import com.example.entity.Transaction;
import com.example.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * Find transactions by from account
     */
    List<Transaction> findByFromAccountOrderByTransactionDateDesc(Account fromAccount);
    
    /**
     * Find transactions by to account
     */
    List<Transaction> findByToAccountOrderByTransactionDateDesc(Account toAccount);
    
    /**
     * Find all transactions for a specific account (both incoming and outgoing)
     */
    @Query("SELECT t FROM Transaction t LEFT JOIN FETCH t.fromAccount LEFT JOIN FETCH t.toAccount WHERE t.fromAccount = :account OR t.toAccount = :account ORDER BY t.transactionDate DESC")
    List<Transaction> findByAccount(@Param("account") Account account);
    
    /**
     * Find transactions by transaction type
     */
    List<Transaction> findByTransactionTypeOrderByTransactionDateDesc(TransactionType transactionType);
    
    /**
     * Find transactions between two dates
     */
    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findByTransactionDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find transactions with amount greater than specified value
     */
    List<Transaction> findByAmountGreaterThanOrderByAmountDesc(BigDecimal amount);
    
    /**
     * Find transactions with amount less than specified value
     */
    List<Transaction> findByAmountLessThanOrderByAmountAsc(BigDecimal amount);
    
    /**
     * Get total transaction amount for a specific account
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.fromAccount = :account")
    BigDecimal getTotalOutgoingAmount(@Param("account") Account account);
    
    /**
     * Get total transaction amount received by a specific account
     */
    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.toAccount = :account")
    BigDecimal getTotalIncomingAmount(@Param("account") Account account);
    
    /**
     * Count transactions by type
     */
    long countByTransactionType(TransactionType transactionType);
    
    /**
     * Find recent transactions (last N days)
     */
    @Query("SELECT t FROM Transaction t WHERE t.transactionDate >= :date ORDER BY t.transactionDate DESC")
    List<Transaction> findRecentTransactions(@Param("date") LocalDateTime date);
}