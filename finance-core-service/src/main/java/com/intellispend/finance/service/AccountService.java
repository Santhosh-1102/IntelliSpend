package com.intellispend.finance.service;

import java.math.BigDecimal;
import java.util.List;

import com.intellispend.finance.dto.AccountRequest;
import com.intellispend.finance.dto.AccountResponse;
import com.intellispend.finance.dto.TransferRequest;

public interface AccountService {

    AccountResponse create(Long userId, AccountRequest request);

    List<AccountResponse> listMyAccounts(Long userId);

    AccountResponse getById(Long userId, Long accountId);

    AccountResponse update(Long userId, Long accountId, AccountRequest request);

    void delete(Long userId, Long accountId);

    void transfer(Long userId, TransferRequest request);

    BigDecimal calculateNetWorth(Long userId);
}
