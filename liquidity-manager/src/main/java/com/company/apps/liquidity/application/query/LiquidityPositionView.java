package com.company.apps.liquidity.application.query;

import java.math.BigDecimal;

public record LiquidityPositionView(
        String accountId,
        BigDecimal balance,
        BigDecimal reserved,
        BigDecimal available,
        String currency
) {}
