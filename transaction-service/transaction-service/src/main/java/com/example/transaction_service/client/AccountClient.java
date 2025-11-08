package com.example.transaction_service.client;

import com.example.account_service.dto.AccountResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@FeignClient(name = "account-service", url = "http://localhost:8081")
public interface AccountClient {

    // ✅ Get account by ID
    @GetMapping("/api/accounts/{accountId}")
    AccountResponse getAccountById(@PathVariable("accountId") Long accountId);

    // ✅ Update account balance
    @PutMapping("/api/accounts/{accountId}/balance")
    ResponseEntity<AccountResponse> updateAccountBalance(
            @PathVariable("accountId") Long accountId,
            @RequestBody BigDecimal balance);
}




