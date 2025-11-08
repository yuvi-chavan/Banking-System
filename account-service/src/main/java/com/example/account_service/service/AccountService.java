package com.example.account_service.service;

import com.example.account_service.dto.AccountRequest;
import com.example.account_service.dto.AccountResponse;
import com.example.account_service.model.Account;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountResponse save(AccountRequest accountRequest);

    AccountResponse findById(Long accountNo);

    List<AccountResponse> findAll();

    AccountResponse update(Long accountNo, AccountRequest accountRequest);

    void delete(Long accountNo);

    Account updateAccountBalance(Long accountNo, BigDecimal newBalance);


}
