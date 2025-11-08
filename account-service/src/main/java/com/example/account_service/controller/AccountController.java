package com.example.account_service.controller;

import com.example.account_service.dto.AccountRequest;
import com.example.account_service.dto.AccountResponse;
import com.example.account_service.model.Account;
import com.example.account_service.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Validated @RequestBody AccountRequest accountRequest) {
        log.info("Received request to create account: {}", accountRequest);
        return new ResponseEntity<>(accountService.save(accountRequest), HttpStatus.CREATED);
    }

    @GetMapping("/{accountNo}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long accountNo) {
        log.info("Received request to get account by accountNo: {}", accountNo);
        return ResponseEntity.ok(accountService.findById(accountNo));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        log.info("Received request to get all accounts");
        return ResponseEntity.ok(accountService.findAll());
    }

    // --- Update account ---
    @PutMapping("/{accountNo}")
    public ResponseEntity<AccountResponse> updateAccount(
            @PathVariable Long accountNo,
            @Validated @RequestBody AccountRequest accountRequest) {
        log.info("Received request to update account {}: {}", accountNo, accountRequest);
        return ResponseEntity.ok(accountService.update(accountNo, accountRequest));
    }

    // --- Delete account ---
    @DeleteMapping("/{accountNo}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long accountNo) {
        log.info("Received request to delete account with accountNo: {}", accountNo);
        accountService.delete(accountNo);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @PutMapping("/{accountNo}/balance")
    public ResponseEntity<AccountResponse> updateBalance(
            @PathVariable Long accountNo,
            @RequestBody BigDecimal balance) {

        Account account = accountService.updateAccountBalance(accountNo, balance);

        AccountResponse response = new AccountResponse();
        response.setAccountNo(account.getAccountNo());
        response.setBalance(account.getBalance());
        response.setCustomerId(account.getCustomerId());

        return ResponseEntity.ok(response);
    }



}

