package com.company.apps.common.logging;

import org.slf4j.MDC;

public final class CorrelationContext {
    private CorrelationContext() {}

    public static String currentCorrelationId() {
        String value = MDC.get(CorrelationIds.MDC_KEY);
        return CorrelationIds.isValid(value) ? value : CorrelationIds.newId();
    }
}
