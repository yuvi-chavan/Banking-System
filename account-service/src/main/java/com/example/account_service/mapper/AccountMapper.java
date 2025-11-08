package com.example.account_service.mapper;

import com.example.account_service.dto.AccountRequest;
import com.example.account_service.dto.AccountResponse;
import com.example.account_service.model.Account;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AccountMapper {

    // Map AccountRequest → Account entity
    public Account toAccount(AccountRequest request) {
        if (request == null) return null;

        return Account.builder()
                .customerId(request.getCustomerId())
                .balance(request.getBalance())
                .accountType(request.getAccountType())
                .build();
    }

    // Map Account → AccountResponse DTO
    public AccountResponse toAccountResponse(Account account) {
        if (account == null) return null;

        return AccountResponse.builder()
                .accountNo(account.getAccountNo())
                .customerId(account.getCustomerId())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .build();
    }

    // Update existing Account from AccountRequest (ignore nulls)
    public void updateAccountFromRequest(AccountRequest request, Account account) {
        if (request == null || account == null) return;

        if (request.getCustomerId() != null) {
            account.setCustomerId(request.getCustomerId());
        }
        if (request.getBalance() != null) {
            account.setBalance(request.getBalance());
        }
        if (request.getAccountType() != null) {
            account.setAccountType(request.getAccountType());
        }
    }

    // Map List<Account> → List<AccountResponse>
    public List<AccountResponse> toAccountResponseList(List<Account> accounts) {
        return accounts.stream()
                .map(this::toAccountResponse)
                .collect(Collectors.toList());
    }
}
