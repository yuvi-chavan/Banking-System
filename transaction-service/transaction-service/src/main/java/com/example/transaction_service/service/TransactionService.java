package com.example.transaction_service.service;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.dto.TransactionResponse;

import java.util.List;

public interface TransactionService {

    TransactionResponse createTransaction(TransactionRequest request);

    List<TransactionResponse> getTransactionsByCustomer(Long customerId);

    List<TransactionResponse> getTransactionsByAccount(Long accountId);
}




