package com.company.apps.liquidity.application.handler;

import com.company.apps.liquidity.application.query.LiquidityPositionView;
import com.company.apps.liquidity.domain.model.LiquidityAccount;
import com.company.apps.liquidity.domain.repository.LiquidityAccountRepository;
import org.springframework.stereotype.Service;

@Service
public class GetLiquidityPositionHandler {
    private final LiquidityAccountRepository repository;

    public GetLiquidityPositionHandler(LiquidityAccountRepository repository) {
        this.repository = repository;
    }

    public LiquidityPositionView handle(String accountId) {
        LiquidityAccount account = repository.findByAccountId(accountId)
                .orElseThrow(() -> new IllegalArgumentException("liquidity account not found"));
        return new LiquidityPositionView(account.accountId(), account.balance().amount(), account.reserved().amount(),
                account.available().amount(), account.balance().currency().getCurrencyCode());
    }
}
