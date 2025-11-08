package com.example.transaction_service.service;

import com.example.transaction_service.client.CustomerClient;
import com.example.transaction_service.client.AccountClient;
import com.example.transaction_service.dto.TransactionRequest;
import com.example.transaction_service.dto.TransactionResponse;
import com.example.transaction_service.exception.ResourceNotFoundException;
import com.example.transaction_service.mapper.TransactionMapper;
import com.example.transaction_service.model.Transaction;
import com.example.transaction_service.repository.TransactionRepository;
import com.example.account_service.dto.AccountResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final CustomerClient customerClient;
    private final AccountClient accountClient;

    @Override
    public TransactionResponse createTransaction(TransactionRequest request) {
        log.info("Creating transaction for customer {} and account {}", request.getCustomerId(), request.getAccountId());

        // ✅ 1. Validate customer
        var customer = customerClient.getCustomerById(request.getCustomerId());
        if (customer == null) {
            throw new ResourceNotFoundException("Customer not found with id: " + request.getCustomerId());
        }

        // ✅ 2. Validate account
        AccountResponse account = accountClient.getAccountById(request.getAccountId());
        if (account == null) {
            throw new ResourceNotFoundException("Account not found with id: " + request.getAccountId());
        }

        double amount = request.getAmount().doubleValue();
        String type = request.getType().toUpperCase();

        // ✅ 3. Apply transaction logic
        switch (type.toUpperCase()) {

            case "DEBIT" -> {
                // Compare balances
                if (account.getBalance().compareTo(BigDecimal.valueOf(amount)) < 0) {
                    log.warn("Insufficient balance in account {}", request.getAccountId());
                    throw new RuntimeException("Insufficient balance for debit transaction");
                }

                // Subtract using BigDecimal
                account.setBalance(account.getBalance().subtract(BigDecimal.valueOf(amount)));
            }

            case "CREDIT" -> {
                // Add using BigDecimal
                account.setBalance(account.getBalance().add(BigDecimal.valueOf(amount)));
            }

            default -> throw new IllegalArgumentException("Invalid transaction type: " + request.getType());
        }


        // ✅ 4. Update account balance via Feign client
        // ✅ Update account balance via Feign client
        accountClient.updateAccountBalance(account.getAccountNo(), account.getBalance());


        // ✅ 5. Save transaction record
        Transaction transaction = transactionMapper.toEntity(request);
        transaction.setTimestamp(LocalDateTime.now());
        transaction = transactionRepository.save(transaction);

        log.info("Transaction completed successfully for account {}", request.getAccountId());
        return transactionMapper.toResponse(transaction);
    }

    @Override
    public List<TransactionResponse> getTransactionsByCustomer(Long customerId) {
        List<Transaction> transactions = transactionRepository.findByCustomerId(customerId);
        return transactions.stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransactionResponse> getTransactionsByAccount(Long accountId) {
        List<Transaction> transactions = transactionRepository.findByAccountId(accountId);
        return transactions.stream()
                .map(transactionMapper::toResponse)
                .collect(Collectors.toList());
    }
}
