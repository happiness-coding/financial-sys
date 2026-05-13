package com.company.apps.liquidity.domain.model;

import com.company.apps.common.money.Money;

public class LiquidityAccount {
    private final String accountId;
    private Money balance;
    private Money reserved;

    public LiquidityAccount(String accountId, Money balance, Money reserved) {
        if (accountId == null || accountId.isBlank()) throw new IllegalArgumentException("accountId is required");
        this.accountId = accountId;
        this.balance = balance;
        this.reserved = reserved;
    }

    public String accountId() { return accountId; }
    public Money balance() { return balance; }
    public Money reserved() { return reserved; }
    public Money available() { return balance.subtract(reserved); }

    public void reserve(Money amount) {
        if (amount.isNegative()) throw new IllegalArgumentException("amount must not be negative");
        if (amount.isGreaterThan(available())) throw new IllegalArgumentException("insufficient liquidity");
        reserved = reserved.add(amount);
    }
}
