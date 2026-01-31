package com.starenterprisesolutions.fintechplatform.investment.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvestmentAccountRepository extends JpaRepository<InvestmentAccount, UUID> {

    Optional<InvestmentAccount> findByUserId(UUID userId);

    Optional<InvestmentAccount> findByAlpacaAccountId(String alpacaAccountId);
    
    boolean existsByUserId(UUID userId);

    Optional<InvestmentAccount> findByUserIdAndStatus(UUID userId, AccountStatus status);
}