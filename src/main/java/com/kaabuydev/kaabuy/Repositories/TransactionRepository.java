package com.kaabuydev.kaabuy.Repositories;

import com.kaabuydev.kaabuy.Models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    // Get all transactions ordered by date descending
    List<Transaction> findAllByOrderByTransactionDateDesc();

    // Search transactions by customer name
    @Query("SELECT t FROM Transaction t WHERE LOWER(t.customer.customerName) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY t.transactionDate DESC")
    List<Transaction> searchByCustomerName(@Param("keyword") String keyword);

    // Filter by date range
    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    // Filter by payment method
    List<Transaction> findByPaymentMethodIgnoreCaseOrderByTransactionDateDesc(String paymentMethod);

    // Filter by customer ID
    List<Transaction> findByCustomer_CustomerIdOrderByTransactionDateDesc(Integer customerId);

    // Filter by order ID
    List<Transaction> findByOrder_OrderIdOrderByTransactionDateDesc(Integer orderId);

    // Get today's transactions
    @Query("SELECT t FROM Transaction t WHERE DATE(t.transactionDate) = CURRENT_DATE ORDER BY t.transactionDate DESC")
    List<Transaction> findTodayTransactions();

    // Get distinct payment methods
    @Query("SELECT DISTINCT t.paymentMethod FROM Transaction t")
    List<String> findDistinctPaymentMethods();
}
