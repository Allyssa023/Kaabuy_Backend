package com.kaabuydev.kaabuy.Repositories;

import com.kaabuydev.kaabuy.Models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    // Get all transactions ordered by date descending
    List<Transaction> findAllByOrderByTransactionDateDesc();

    // Search transactions by customer name
    @Query("SELECT t FROM Transaction t WHERE LOWER(t.customer.customerName) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY t.transactionDate DESC")
    List<Transaction> searchByCustomerName(@Param("keyword") String keyword);
}
