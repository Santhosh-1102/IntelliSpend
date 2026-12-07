package com.intellispend.finance.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.intellispend.common.enums.AccountType;
import com.intellispend.common.enums.TransactionType;
import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.event.TransactionCreatedEvent;
import com.intellispend.common.exception.BusinessRuleException;
import com.intellispend.finance.dto.TransactionRequest;
import com.intellispend.finance.dto.TransactionResponse;
import com.intellispend.finance.entity.Budget;
import com.intellispend.finance.entity.FinancialAccount;
import com.intellispend.finance.entity.TransactionRecord;
import com.intellispend.finance.event.FinanceEventPublisher;
import com.intellispend.finance.repository.BudgetRepository;
import com.intellispend.finance.repository.FinancialAccountRepository;
import com.intellispend.finance.repository.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private FinancialAccountRepository accountRepository;
    @Mock
    private BudgetRepository budgetRepository;
    @Mock
    private FinanceEventPublisher eventPublisher;

    private TransactionServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new TransactionServiceImpl(transactionRepository, accountRepository, budgetRepository, eventPublisher);
    }

    @Test
    void createExpenseDeductsBalanceAndPublishesBudgetThresholdEvent() {
        FinancialAccount account = new FinancialAccount();
        account.setId(1L);
        account.setUserId(100L);
        account.setName("Main Savings");
        account.setAccountType(AccountType.SAVINGS);
        account.setBalance(new BigDecimal("10000.00"));

        Budget budget = new Budget();
        budget.setId(5L);
        budget.setUserId(100L);
        budget.setCategory("FOOD");
        budget.setLimitAmount(new BigDecimal("5000.00"));
        budget.setBudgetMonth(LocalDate.of(2026, 12, 1));
        budget.setAlertThresholdPercent(80);

        when(accountRepository.findByIdAndUserId(1L, 100L)).thenReturn(Optional.of(account));
        when(budgetRepository.findByUserIdAndCategoryIgnoreCaseAndBudgetMonth(100L, "FOOD", LocalDate.of(2026, 12, 1)))
                .thenReturn(Optional.of(budget));
        when(transactionRepository.save(any(TransactionRecord.class))).thenAnswer(inv -> {
            TransactionRecord r = inv.getArgument(0);
            r.setId(77L);
            return r;
        });
        when(transactionRepository.sumExpenseByUserAndCategoryAndPeriod(any(), any(), any(), any()))
                .thenReturn(new BigDecimal("4500.00"));

        TransactionRequest req = new TransactionRequest(
                1L, null, TransactionType.EXPENSE, new BigDecimal("450.00"),
                "food", "Swiggy", "Dinner", "UPI", LocalDateTime.of(2026, 12, 5, 20, 0), false);

        TransactionResponse response = service.create(100L, req);

        assertThat(response.id()).isEqualTo(77L);
        assertThat(response.category()).isEqualTo("FOOD");
        assertThat(account.getBalance()).isEqualByComparingTo("9550.00");
        verify(eventPublisher).publishTransactionCreated(any(TransactionCreatedEvent.class));
        verify(eventPublisher).publishBudgetThreshold(any(BudgetThresholdEvent.class));
    }

    @Test
    void createRejectsTransferType() {
        TransactionRequest req = new TransactionRequest(
                1L, null, TransactionType.TRANSFER, new BigDecimal("100.00"),
                "TRANSFER", null, "Move", null, null, false);

        assertThatThrownBy(() -> service.create(100L, req))
                .isInstanceOf(BusinessRuleException.class);
    }
}
