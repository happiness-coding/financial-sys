package com.company.apps.liquidity.application.command;

import com.company.apps.common.money.Money;

public record ReserveLiquidityCommand(String accountId, Money amount) {}
