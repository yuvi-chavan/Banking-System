package com.example.account_service.service.impl;

import com.example.account_service.client.CustomerClient;
import com.example.account_service.dto.AccountRequest;
import com.example.account_service.dto.AccountResponse;
import com.example.account_service.exception.ResourceNotFoundException;
import com.example.account_service.mapper.AccountMapper;
import com.example.account_service.model.Account;
import com.example.account_service.repository.AccountRepository;
import com.example.account_service.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerClient customerClient;
    private final AccountMapper accountMapper;

    @Autowired
    public AccountServiceImpl(AccountRepository accountRepository,
                              CustomerClient customerClient,
                              AccountMapper accountMapper) {
        this.accountRepository = accountRepository;
        this.customerClient = customerClient;
        this.accountMapper = accountMapper;
    }

    @Override
    public AccountResponse save(AccountRequest accountRequest) {
        log.info("Saving new account for customerId: {}", accountRequest.getCustomerId());

        // Check if customer exists
        boolean customerExists = customerClient.existsById(accountRequest.getCustomerId());
        if (!customerExists) {
            log.error("Customer not found with id: {}", accountRequest.getCustomerId());
            throw new ResourceNotFoundException("Customer not found with id: " + accountRequest.getCustomerId());
        }

        // Map and save
        Account newAccount = accountMapper.toAccount(accountRequest);
        newAccount = accountRepository.save(newAccount);

        log.info("Account saved successfully with accountNo: {}", newAccount.getAccountNo());
        return accountMapper.toAccountResponse(newAccount);
    }

    @Override
    @Cacheable(value = "accounts", key = "#accountNo")
    public AccountResponse findById(Long accountNo) {
        log.info("Fetching account with accountNo: {}", accountNo);

        Account account = accountRepository.findById(accountNo)
                .orElseThrow(() -> {
                    log.error("Account not found with accountNo: {}", accountNo);
                    return new ResourceNotFoundException("Account Not Found with accountNo: " + accountNo);
                });

        return accountMapper.toAccountResponse(account);
    }

    @Override
    public List<AccountResponse> findAll() {
        log.info("Fetching all accounts");

        List<Account> accounts = accountRepository.findAll();

        // Map to DTO manually
        List<AccountResponse> accountResponses = accountMapper.toAccountResponseList(accounts);

        // Debug log
        accountResponses.forEach(acc -> System.out.println("DEBUG AccountResponse: " + acc));
        log.info("Total accounts found: {}", accountResponses.size());

        return accountResponses;
    }

    @Override
    public AccountResponse update(Long accountNo, AccountRequest accountRequest) {
        log.info("Updating account with accountNo: {}", accountNo);

        // Fetch existing account
        Account existingAccount = accountRepository.findById(accountNo)
                .orElseThrow(() -> {
                    log.error("Account not found with accountNo: {}", accountNo);
                    return new ResourceNotFoundException("Account Not Found with accountNo: " + accountNo);
                });

        // Verify customer if updated
        if (!existingAccount.getCustomerId().equals(accountRequest.getCustomerId())) {
            boolean customerExists = customerClient.existsById(accountRequest.getCustomerId());
            if (!customerExists) {
                log.error("Customer not found with id: {}", accountRequest.getCustomerId());
                throw new ResourceNotFoundException(
                        "Customer not found with id: " + accountRequest.getCustomerId()
                );
            }
        }

        // Map updated fields using manual mapper
        accountMapper.updateAccountFromRequest(accountRequest, existingAccount);

        // Save updated account
        Account updatedAccount = accountRepository.save(existingAccount);
        log.info("Account updated successfully with accountNo: {}", updatedAccount.getAccountNo());

        return accountMapper.toAccountResponse(updatedAccount);
    }

    @Override
    public void delete(Long accountNo) {
        log.info("Deleting account with accountNo: {}", accountNo);

        Account account = accountRepository.findById(accountNo)
                .orElseThrow(() -> {
                    log.error("Account not found with accountNo: {}", accountNo);
                    return new ResourceNotFoundException("Account Not Found with accountNo: " + accountNo);
                });

        accountRepository.delete(account);
        log.info("Account deleted successfully with accountNo: {}", accountNo);
    }

    public Account updateAccountBalance(Long accountNo, BigDecimal newBalance) {
        Account account = accountRepository.findById(accountNo)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountNo));
        account.setBalance(newBalance);
        return accountRepository.save(account);
    }

}
