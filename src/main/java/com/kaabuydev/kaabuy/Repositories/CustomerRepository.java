package com.kaabuydev.kaabuy.Repositories;

import com.kaabuydev.kaabuy.Models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

    // Search by customer name
    List<Customer> findByCustomerNameContainingIgnoreCase(String customerName);

    // Find by email
    Customer findByEmail(String email);

    // Check if email exists
    Boolean existsByEmail(String email);

    // Find by contact number
    Customer findByContactNumber(String contactNumber);

    // Find customers with utang (those who have transactions with UTANG/CREDIT payment method)
    @Query("SELECT DISTINCT c FROM Customer c JOIN c.transactions t WHERE LOWER(t.paymentMethod) IN ('utang', 'credit')")
    List<Customer> findCustomersWithUtang();
}
