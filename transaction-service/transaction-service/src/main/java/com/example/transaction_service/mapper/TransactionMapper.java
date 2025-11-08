package com.example.transaction_service.mapper;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.dto.TransactionResponse;
import com.example.transaction_service.model.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {

    // Map TransactionRequest → Transaction entity
    public Transaction toEntity(TransactionRequest request) {
        if (request == null) return null;

        Transaction transaction = new Transaction();
        transaction.setAccountId(request.getAccountId());
        transaction.setCustomerId(request.getCustomerId());
        transaction.setAmount(request.getAmount());
        transaction.setType(request.getType());
        // timestamp is automatically set via @PrePersist in the entity
        return transaction;
    }

    // Map Transaction → TransactionResponse DTO
    public TransactionResponse toResponse(Transaction transaction) {
        if (transaction == null) return null;

        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setAccountId(transaction.getAccountId());
        response.setCustomerId(transaction.getCustomerId());
        response.setAmount(transaction.getAmount());
        response.setType(transaction.getType());
        response.setTimestamp(transaction.getTimestamp()); // read from entity
        return response;
    }
}
