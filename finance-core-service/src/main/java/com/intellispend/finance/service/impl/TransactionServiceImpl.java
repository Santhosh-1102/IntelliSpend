package com.intellispend.finance.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.common.dto.PagedResponse;
import com.intellispend.common.enums.TransactionType;
import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.event.TransactionCreatedEvent;
import com.intellispend.common.exception.BusinessRuleException;
import com.intellispend.common.exception.ResourceNotFoundException;
import com.intellispend.finance.dto.TransactionRequest;
import com.intellispend.finance.dto.TransactionResponse;
import com.intellispend.finance.entity.Budget;
import com.intellispend.finance.entity.FinancialAccount;
import com.intellispend.finance.entity.TransactionRecord;
import com.intellispend.finance.event.FinanceEventPublisher;
import com.intellispend.finance.repository.BudgetRepository;
import com.intellispend.finance.repository.FinancialAccountRepository;
import com.intellispend.finance.repository.TransactionRepository;
import com.intellispend.finance.service.TransactionService;

import jakarta.persistence.criteria.Predicate;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionServiceImpl.class);

    private final TransactionRepository transactionRepository;
    private final FinancialAccountRepository accountRepository;
    private final BudgetRepository budgetRepository;
    private final FinanceEventPublisher eventPublisher;

    public TransactionServiceImpl(
            TransactionRepository transactionRepository,
            FinancialAccountRepository accountRepository,
            BudgetRepository budgetRepository,
            FinanceEventPublisher eventPublisher) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.budgetRepository = budgetRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public TransactionResponse create(Long userId, TransactionRequest request) {
        if (request.type() == TransactionType.TRANSFER) {
            throw new BusinessRuleException("Use /api/v1/accounts/transfer for inter-account transfers");
        }

        FinancialAccount account = findOwnedAccount(userId, request.accountId());
        Budget budget = resolveBudget(userId, request);

        TransactionRecord record = new TransactionRecord();
        applyRequest(record, userId, account, budget, request);
        applyBalanceDelta(account, record.getType(), record.getAmount(), false);

        accountRepository.save(account);
        TransactionRecord saved = transactionRepository.save(record);
        log.info("Created transaction id={} userId={} type={} amount={}", saved.getId(), userId, saved.getType(), saved.getAmount());

        publishTransactionEvents(saved, budget);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse getById(Long userId, Long transactionId) {
        return toResponse(findOwnedTransaction(userId, transactionId));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<TransactionResponse> search(
            Long userId,
            TransactionType type,
            String category,
            Long accountId,
            String merchant,
            LocalDateTime from,
            LocalDateTime to,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            int page,
            int size) {

        Specification<TransactionRecord> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("userId"), userId));
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (category != null && !category.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("category")), category.trim().toUpperCase()));
            }
            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }
            if (merchant != null && !merchant.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("merchant")), "%" + merchant.trim().toLowerCase() + "%"));
            }
            if (from != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("occurredAt"), from));
            }
            if (to != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("occurredAt"), to));
            }
            if (minAmount != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), minAmount));
            }
            if (maxAmount != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("amount"), maxAmount));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        int safePage = Math.max(0, page);
        int safeSize = Math.min(100, Math.max(1, size));
        Page<TransactionRecord> result = transactionRepository.findAll(
                spec, PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "occurredAt")));

        List<TransactionResponse> content = result.getContent().stream().map(TransactionServiceImpl::toResponse).toList();
        return new PagedResponse<>(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Override
    @Transactional
    public TransactionResponse update(Long userId, Long transactionId, TransactionRequest request) {
        if (request.type() == TransactionType.TRANSFER) {
            throw new BusinessRuleException("Inter-account transfers cannot be modified via transaction update");
        }
        TransactionRecord existing = findOwnedTransaction(userId, transactionId);
        FinancialAccount oldAccount = existing.getAccount();
        applyBalanceDelta(oldAccount, existing.getType(), existing.getAmount(), true);
        accountRepository.save(oldAccount);

        FinancialAccount newAccount = existing.getAccount().getId().equals(request.accountId())
                ? oldAccount
                : findOwnedAccount(userId, request.accountId());
        Budget budget = resolveBudget(userId, request);

        applyRequest(existing, userId, newAccount, budget, request);
        applyBalanceDelta(newAccount, existing.getType(), existing.getAmount(), false);
        accountRepository.save(newAccount);

        TransactionRecord saved = transactionRepository.save(existing);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long transactionId) {
        TransactionRecord existing = findOwnedTransaction(userId, transactionId);
        FinancialAccount account = existing.getAccount();
        applyBalanceDelta(account, existing.getType(), existing.getAmount(), true);
        accountRepository.save(account);
        transactionRepository.delete(existing);
        log.info("Deleted transaction id={} userId={}", transactionId, userId);
    }

    private void applyRequest(
            TransactionRecord record,
            Long userId,
            FinancialAccount account,
            Budget budget,
            TransactionRequest request) {
        record.setUserId(userId);
        record.setAccount(account);
        record.setBudget(budget);
        record.setType(request.type());
        record.setAmount(request.amount());
        record.setCategory(request.category().trim().toUpperCase());
        record.setMerchant(request.merchant() != null ? request.merchant().trim() : null);
        record.setDescription(request.description().trim());
        record.setPaymentMethod(request.paymentMethod() != null ? request.paymentMethod().trim().toUpperCase() : null);
        record.setOccurredAt(request.occurredAt() != null ? request.occurredAt() : LocalDateTime.now());
        record.setRecurring(request.recurring());
    }

    private void applyBalanceDelta(FinancialAccount account, TransactionType type, BigDecimal amount, boolean reverse) {
        BigDecimal signedDelta = switch (type) {
            case INCOME -> amount;
            case EXPENSE, TRANSFER -> amount.negate();
        };
        if (reverse) {
            signedDelta = signedDelta.negate();
        }
        account.setBalance(account.getBalance().add(signedDelta));
    }

    private Budget resolveBudget(Long userId, TransactionRequest request) {
        if (request.budgetId() != null) {
            return budgetRepository.findByIdAndUserId(request.budgetId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + request.budgetId()));
        }
        if (request.type() == TransactionType.EXPENSE) {
            LocalDate month = (request.occurredAt() != null ? request.occurredAt().toLocalDate() : LocalDate.now())
                    .withDayOfMonth(1);
            return budgetRepository.findByUserIdAndCategoryIgnoreCaseAndBudgetMonth(
                    userId, request.category().trim().toUpperCase(), month).orElse(null);
        }
        return null;
    }

    private void publishTransactionEvents(TransactionRecord saved, Budget budget) {
        eventPublisher.publishTransactionCreated(new TransactionCreatedEvent(
                saved.getId(),
                saved.getUserId(),
                saved.getAccount().getId(),
                saved.getAmount(),
                saved.getType(),
                saved.getCategory(),
                saved.getMerchant(),
                saved.getDescription(),
                saved.getPaymentMethod(),
                saved.getOccurredAt(),
                Instant.now()
        ));

        if (saved.getType() == TransactionType.EXPENSE && budget != null) {
            LocalDateTime start = budget.getBudgetMonth().withDayOfMonth(1).atStartOfDay();
            LocalDateTime end = start.plusMonths(1);
            BigDecimal spent = transactionRepository.sumExpenseByUserAndCategoryAndPeriod(
                    saved.getUserId(), budget.getCategory(), start, end);
            if (budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal utilization = spent.multiply(BigDecimal.valueOf(100))
                        .divide(budget.getLimitAmount(), 2, RoundingMode.HALF_UP);
                if (utilization.compareTo(BigDecimal.valueOf(budget.getAlertThresholdPercent())) >= 0) {
                    eventPublisher.publishBudgetThreshold(new BudgetThresholdEvent(
                            budget.getId(),
                            saved.getUserId(),
                            budget.getCategory(),
                            budget.getLimitAmount(),
                            spent,
                            utilization,
                            Instant.now()
                    ));
                }
            }
        }
    }

    private FinancialAccount findOwnedAccount(Long userId, Long accountId) {
        return accountRepository.findByIdAndUserId(accountId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    private TransactionRecord findOwnedTransaction(Long userId, Long transactionId) {
        return transactionRepository.findByIdAndUserId(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + transactionId));
    }

    public static TransactionResponse toResponse(TransactionRecord tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getUserId(),
                tx.getAccount().getId(),
                tx.getAccount().getName(),
                tx.getBudget() != null ? tx.getBudget().getId() : null,
                tx.getType(),
                tx.getAmount(),
                tx.getCategory(),
                tx.getMerchant(),
                tx.getDescription(),
                tx.getPaymentMethod(),
                tx.getOccurredAt(),
                tx.isRecurring(),
                tx.isAnomalyFlagged(),
                tx.getCreatedAt()
        );
    }
}
