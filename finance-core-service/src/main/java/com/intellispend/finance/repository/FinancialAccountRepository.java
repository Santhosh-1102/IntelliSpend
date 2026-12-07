package com.intellispend.finance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.finance.entity.FinancialAccount;

public interface FinancialAccountRepository extends JpaRepository<FinancialAccount, Long> {

    List<FinancialAccount> findByUserIdOrderByCreatedAtAsc(Long userId);

    Optional<FinancialAccount> findByIdAndUserId(Long id, Long userId);
}
