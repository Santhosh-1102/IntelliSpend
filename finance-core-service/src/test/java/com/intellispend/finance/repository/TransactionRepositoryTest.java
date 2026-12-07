package com.intellispend.finance.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.intellispend.common.enums.AccountType;
import com.intellispend.common.enums.TransactionType;
import com.intellispend.finance.entity.FinancialAccount;
import com.intellispend.finance.entity.TransactionRecord;

@DataJpaTest
@ActiveProfiles("test")
class TransactionRepositoryTest {

    @Autowired
    private FinancialAccountRepository accountRepository;
    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void aggregatesExpensesByCategoryAndType() {
        FinancialAccount acc = new FinancialAccount();
        acc.setUserId(1L);
        acc.setName("Salary");
        acc.setAccountType(AccountType.SALARY);
        acc.setBalance(new BigDecimal("50000.00"));
        acc = accountRepository.save(acc);

        TransactionRecord t1 = new TransactionRecord();
        t1.setUserId(1L);
        t1.setAccount(acc);
        t1.setType(TransactionType.EXPENSE);
        t1.setAmount(new BigDecimal("450.00"));
        t1.setCategory("FOOD");
        t1.setMerchant("Zomato");
        t1.setDescription("Lunch");
        t1.setOccurredAt(LocalDateTime.of(2026, 12, 2, 13, 0));

        TransactionRecord t2 = new TransactionRecord();
        t2.setUserId(1L);
        t2.setAccount(acc);
        t2.setType(TransactionType.INCOME);
        t2.setAmount(new BigDecimal("45000.00"));
        t2.setCategory("SALARY");
        t2.setMerchant("Employer");
        t2.setDescription("Dec Salary");
        t2.setOccurredAt(LocalDateTime.of(2026, 12, 1, 9, 0));

        transactionRepository.saveAllAndFlush(List.of(t1, t2));

        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2027, 1, 1, 0, 0);

        BigDecimal income = transactionRepository.sumByUserAndTypeAndPeriod(1L, TransactionType.INCOME, start, end);
        BigDecimal food = transactionRepository.sumExpenseByUserAndCategoryAndPeriod(1L, "FOOD", start, end);

        assertThat(income).isEqualByComparingTo("45000.00");
        assertThat(food).isEqualByComparingTo("450.00");
    }
}
