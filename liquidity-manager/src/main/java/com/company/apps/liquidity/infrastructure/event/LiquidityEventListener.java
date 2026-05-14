package com.company.apps.liquidity.infrastructure.event;

import com.company.apps.access.domain.event.CoreBankPaymentMessageReceivedEvent;
import com.company.apps.common.logging.CorrelationIds;
import com.company.apps.common.logging.LogContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LiquidityEventListener {
    private static final Logger log = LoggerFactory.getLogger(LiquidityEventListener.class);

    @EventListener
    void on(CoreBankPaymentMessageReceivedEvent event) {
        try (LogContext ignored = LogContext.with(
                "module", "liquidity-manager",
                "operation", "handleCoreBankPaymentMessageReceived",
                "logCode", "AWM-LIQUIDITY-EVENT-001",
                CorrelationIds.MDC_KEY, event.correlationId(),
                "eventId", event.eventId(),
                "workflowId", event.workflowId(),
                "messageId", event.messageId(),
                "messageType", event.messageType(),
                "status", "RECEIVED"
        )) {
            log.info("Core bank payment message received event handled");
        }
    }
}
