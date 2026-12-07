package com.intellispend.finance.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.common.enums.AccountType;
import com.intellispend.common.enums.TransactionType;
import com.intellispend.common.event.TransactionCreatedEvent;
import com.intellispend.common.exception.BusinessRuleException;
import com.intellispend.common.exception.ResourceNotFoundException;
import com.intellispend.finance.dto.AccountRequest;
import com.intellispend.finance.dto.AccountResponse;
import com.intellispend.finance.dto.TransferRequest;
import com.intellispend.finance.entity.FinancialAccount;
import com.intellispend.finance.entity.TransactionRecord;
import com.intellispend.finance.event.FinanceEventPublisher;
import com.intellispend.finance.repository.FinancialAccountRepository;
import com.intellispend.finance.repository.TransactionRepository;
import com.intellispend.finance.service.AccountService;

@Service
public class AccountServiceImpl implements AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountServiceImpl.class);

    private final FinancialAccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final FinanceEventPublisher eventPublisher;

    public AccountServiceImpl(
            FinancialAccountRepository accountRepository,
            TransactionRepository transactionRepository,
            FinanceEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public AccountResponse create(Long userId, AccountRequest request) {
        FinancialAccount account = new FinancialAccount();
        account.setUserId(userId);
        account.setName(request.name().trim());
        account.setAccountType(request.accountType());
        account.setBalance(request.initialBalance() != null ? request.initialBalance() : BigDecimal.ZERO);
        account.setCurrency(request.currency() != null ? request.currency() : "INR");
        account.setInstitution(request.institution());

        FinancialAccount saved = accountRepository.save(account);
        log.info("Created financial account id={} userId={} type={}", saved.getId(), userId, saved.getAccountType());
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> listMyAccounts(Long userId) {
        return accountRepository.findByUserIdOrderByCreatedAtAsc(userId)
                .stream()
                .map(AccountServiceImpl::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getById(Long userId, Long accountId) {
        return toResponse(findOwnedAccount(userId, accountId));
    }

    @Override
    @Transactional
    public AccountResponse update(Long userId, Long accountId, AccountRequest request) {
        FinancialAccount account = findOwnedAccount(userId, accountId);
        account.setName(request.name().trim());
        account.setAccountType(request.accountType());
        if (request.currency() != null) {
            account.setCurrency(request.currency());
        }
        account.setInstitution(request.institution());
        return toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long accountId) {
        FinancialAccount account = findOwnedAccount(userId, accountId);
        accountRepository.delete(account);
        log.info("Deleted financial account id={} userId={}", accountId, userId);
    }

    @Override
    @Transactional
    public void transfer(Long userId, TransferRequest request) {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new BusinessRuleException("Source and destination accounts must be different");
        }
        FinancialAccount from = findOwnedAccount(userId, request.fromAccountId());
        FinancialAccount to = findOwnedAccount(userId, request.toAccountId());

        if (from.getAccountType() != AccountType.CREDIT_CARD && from.getBalance().compareTo(request.amount()) < 0) {
            throw new BusinessRuleException("Insufficient balance in source account");
        }

        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));
        accountRepository.save(from);
        accountRepository.save(to);

        TransactionRecord tx = new TransactionRecord();
        tx.setUserId(userId);
        tx.setAccount(from);
        tx.setType(TransactionType.TRANSFER);
        tx.setAmount(request.amount());
        tx.setCategory("TRANSFER");
        tx.setMerchant(to.getName());
        tx.setDescription(request.description() != null && !request.description().isBlank()
                ? request.description().trim()
                : "Transfer from " + from.getName() + " to " + to.getName());
        tx.setPaymentMethod("INTERNAL_TRANSFER");
        tx.setOccurredAt(LocalDateTime.now());
        TransactionRecord savedTx = transactionRepository.save(tx);

        eventPublisher.publishTransactionCreated(new TransactionCreatedEvent(
                savedTx.getId(),
                userId,
                from.getId(),
                savedTx.getAmount(),
                savedTx.getType(),
                savedTx.getCategory(),
                savedTx.getMerchant(),
                savedTx.getDescription(),
                savedTx.getPaymentMethod(),
                savedTx.getOccurredAt(),
                Instant.now()
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateNetWorth(Long userId) {
        return accountRepository.findByUserIdOrderByCreatedAtAsc(userId).stream()
                .map(FinancialAccount::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private FinancialAccount findOwnedAccount(Long userId, Long accountId) {
        return accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    public static AccountResponse toResponse(FinancialAccount a) {
        return new AccountResponse(
                a.getId(),
                a.getUserId(),
                a.getName(),
                a.getAccountType(),
                a.getBalance(),
                a.getCurrency(),
                a.getInstitution(),
                a.getCreatedAt()
        );
    }
}
