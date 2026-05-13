package com.company.apps.liquidity.web.controller;

import com.company.apps.common.money.Money;
import com.company.apps.liquidity.application.command.ReserveLiquidityCommand;
import com.company.apps.liquidity.application.handler.GetLiquidityPositionHandler;
import com.company.apps.liquidity.application.handler.ReserveLiquidityHandler;
import com.company.apps.liquidity.application.query.LiquidityPositionView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/liquidity")
public class LiquidityController {
    private final ReserveLiquidityHandler reserveLiquidityHandler;
    private final GetLiquidityPositionHandler getLiquidityPositionHandler;

    public LiquidityController(ReserveLiquidityHandler reserveLiquidityHandler, GetLiquidityPositionHandler getLiquidityPositionHandler) {
        this.reserveLiquidityHandler = reserveLiquidityHandler;
        this.getLiquidityPositionHandler = getLiquidityPositionHandler;
    }

    @PostMapping("/reserve")
    public ResponseEntity<Void> reserve(@Valid @RequestBody ReserveLiquidityRequest request) {
        reserveLiquidityHandler.handle(new ReserveLiquidityCommand(
                request.accountId(), new Money(request.amount(), java.util.Currency.getInstance(request.currency()))));
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{accountId}")
    public LiquidityPositionView get(@PathVariable String accountId) {
        return getLiquidityPositionHandler.handle(accountId);
    }

    public record ReserveLiquidityRequest(@NotBlank String accountId, @NotNull BigDecimal amount, @NotBlank String currency) {}
}
