package com.company.apps.liquidity.domain.repository;

import com.company.apps.liquidity.domain.model.LiquidityAccount;

import java.util.Optional;

public interface LiquidityAccountRepository {
    Optional<LiquidityAccount> findByAccountId(String accountId);
    LiquidityAccount save(LiquidityAccount account);
}
