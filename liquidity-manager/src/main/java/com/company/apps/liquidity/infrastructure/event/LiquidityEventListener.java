package com.company.apps.liquidity.infrastructure.event;

import com.company.apps.access.domain.event.PaymentInstructionReceivedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LiquidityEventListener {
    private static final Logger log = LoggerFactory.getLogger(LiquidityEventListener.class);

    @EventListener
    void on(PaymentInstructionReceivedEvent event) {
        MDC.put("module", "liquidity-manager");
        try {
            log.info("AWM-LIQUIDITY-EVENT-001 Received payment instruction eventId={} workflowId={} messageId={} messageType={}",
                    event.eventId(), event.workflowId(), event.messageId(), event.messageType());
        } finally {
            MDC.remove("module");
        }
    }
}
