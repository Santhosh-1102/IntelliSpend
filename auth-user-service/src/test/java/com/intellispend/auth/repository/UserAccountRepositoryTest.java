package com.intellispend.auth.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import com.intellispend.auth.entity.UserAccount;

@DataJpaTest
@ActiveProfiles("test")
class UserAccountRepositoryTest {

    @Autowired
    private UserAccountRepository repository;

    @Test
    void normalizesEmailAndEnforcesUniqueness() {
        UserAccount first = new UserAccount();
        first.setName("Priya");
        first.setEmail("Priya.Nair@Example.com");
        first.setPasswordHash("$2a$10$dummyhashvalue123456789012345678901234567890");
        first.setMonthlyIncome(new BigDecimal("45000.00"));
        repository.saveAndFlush(first);

        assertThat(repository.existsByEmailIgnoreCase("priya.nair@example.com")).isTrue();
        assertThat(repository.findByEmailIgnoreCase("PRIYA.NAIR@EXAMPLE.COM")).isPresent();

        UserAccount duplicate = new UserAccount();
        duplicate.setName("Priya Copy");
        duplicate.setEmail("priya.nair@example.com");
        duplicate.setPasswordHash("$2a$10$dummyhashvalue123456789012345678901234567890");

        assertThatThrownBy(() -> repository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
