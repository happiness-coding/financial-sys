package com.company.apps.liquidity.infrastructure.persistence;

import com.company.apps.common.money.Money;
import com.company.apps.liquidity.domain.model.LiquidityAccount;
import com.company.apps.liquidity.domain.repository.LiquidityAccountRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryLiquidityAccountRepository implements LiquidityAccountRepository {
    private final ConcurrentMap<String, LiquidityAccount> store = new ConcurrentHashMap<>();

    public InMemoryLiquidityAccountRepository() {
        save(new LiquidityAccount("ACC-001", Money.of("1000000.00", "USD"), Money.of("0", "USD")));
    }

    @Override
    public Optional<LiquidityAccount> findByAccountId(String accountId) {
        return Optional.ofNullable(store.get(accountId));
    }

    @Override
    public LiquidityAccount save(LiquidityAccount account) {
        store.put(account.accountId(), account);
        return account;
    }
}
