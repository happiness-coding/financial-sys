package com.company.apps.liquidity.domain.model;

import com.company.apps.common.money.Money;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LiquidityAccountTest {

    @Test
    void reservesLiquidityWhenAvailable() {
        LiquidityAccount account = new LiquidityAccount("ACC-001", Money.of("100", "USD"), Money.of("10", "USD"));

        account.reserve(Money.of("25", "USD"));

        assertThat(account.reserved().amount()).isEqualByComparingTo("35");
        assertThat(account.available().amount()).isEqualByComparingTo("65");
    }

    @Test
    void rejectsReservationWhenInsufficientLiquidity() {
        LiquidityAccount account = new LiquidityAccount("ACC-001", Money.of("100", "USD"), Money.of("90", "USD"));

        assertThatThrownBy(() -> account.reserve(Money.of("20", "USD")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("insufficient liquidity");
    }
}
