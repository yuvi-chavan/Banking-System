package com.example.transaction_service.controller;

import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.dto.TransactionResponse;
import com.example.transaction_service.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    // --- Create a new transaction ---
    @PostMapping
    public ResponseEntity<TransactionResponse> createTransaction(@Valid @RequestBody TransactionRequest request) {
        log.info("Received request to create transaction for customer {} and account {}",
                request.getCustomerId(), request.getAccountId());

        TransactionResponse created = transactionService.createTransaction(request);

        if (created == null) {
            log.error("Transaction creation failed for customer {} and account {}",
                    request.getCustomerId(), request.getAccountId());
            return ResponseEntity.badRequest().build();
        }

        log.info("Transaction created successfully with id {}", created.getId());
        return ResponseEntity.ok(created);
    }

    // --- Get all transactions by customer ID ---
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<TransactionResponse>> getByCustomer(@PathVariable Long customerId) {
        log.info("Received request to get transactions for customer {}", customerId);

        List<TransactionResponse> transactions = transactionService.getTransactionsByCustomer(customerId);

        if (transactions == null || transactions.isEmpty()) {
            log.warn("No transactions found for customer {}", customerId);
        }

        return ResponseEntity.ok(transactions);
    }

    // --- Get all transactions by account ID ---
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionResponse>> getByAccount(@PathVariable Long accountId) {
        log.info("Received request to get transactions for account {}", accountId);

        List<TransactionResponse> transactions = transactionService.getTransactionsByAccount(accountId);

        if (transactions == null || transactions.isEmpty()) {
            log.warn("No transactions found for account {}", accountId);
        }

        return ResponseEntity.ok(transactions);
    }
}
