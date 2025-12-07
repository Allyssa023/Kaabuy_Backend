package com.kaabuydev.kaabuy.Services;

import com.kaabuydev.kaabuy.DTO.Transaction.TransactionResponse;
import com.kaabuydev.kaabuy.Exceptions.ResourceNotFoundException;
import com.kaabuydev.kaabuy.Models.Transaction;
import com.kaabuydev.kaabuy.Repositories.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // Get all transactions (ordered by date descending)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Get transaction by ID
    public TransactionResponse getTransactionById(Integer transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", "transactionId", transactionId));
        return mapToResponse(transaction);
    }

    // Search transactions by customer name
    public List<TransactionResponse> searchByCustomerName(String keyword) {
        return transactionRepository.searchByCustomerName(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Helper method to map entity to response
    private TransactionResponse mapToResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getTransactionId(),
                transaction.getTransactionDate(),
                transaction.getAmount(),
                transaction.getPaymentMethod(),
                transaction.getOrder() != null ? transaction.getOrder().getOrderId() : null,
                transaction.getCustomer() != null ? transaction.getCustomer().getCustomerId() : null,
                transaction.getCustomer() != null ? transaction.getCustomer().getCustomerName() : null
        );
    }
}
