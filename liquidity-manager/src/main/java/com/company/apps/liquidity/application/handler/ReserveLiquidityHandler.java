package com.company.apps.liquidity.application.handler;

import com.company.apps.common.event.DomainEventPublisher;
import com.company.apps.common.logging.CorrelationContext;
import com.company.apps.liquidity.application.command.ReserveLiquidityCommand;
import com.company.apps.liquidity.domain.event.LiquidityReservedEvent;
import com.company.apps.liquidity.domain.model.LiquidityAccount;
import com.company.apps.liquidity.domain.repository.LiquidityAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class ReserveLiquidityHandler {
    private static final Logger log = LoggerFactory.getLogger(ReserveLiquidityHandler.class);

    private final LiquidityAccountRepository repository;
    private final DomainEventPublisher eventPublisher;

    public ReserveLiquidityHandler(LiquidityAccountRepository repository, DomainEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void handle(ReserveLiquidityCommand command) {
        MDC.put("module", "liquidity-manager");
        try {
            LiquidityAccount account = repository.findByAccountId(command.accountId())
                    .orElseThrow(() -> new IllegalArgumentException("liquidity account not found"));
            account.reserve(command.amount());
            repository.save(account);

            eventPublisher.publish(new LiquidityReservedEvent(
                    UUID.randomUUID().toString(),
                    CorrelationContext.currentCorrelationId(),
                    Instant.now(),
                    command.accountId(),
                    command.amount().amount(),
                    command.amount().currency().getCurrencyCode()
            ));

            log.info("AWM-LIQUIDITY-RESERVE-001 Liquidity reserved accountId={} amount={} currency={}",
                    command.accountId(), command.amount().amount(), command.amount().currency());
        } finally {
            MDC.remove("module");
        }
    }
}
