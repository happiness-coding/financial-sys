package com.company.apps.common.logging;

import java.util.UUID;

public final class CorrelationIds {
    public static final String HEADER = "X-Correlation-Id";
    public static final String MDC_KEY = "correlationId";

    private CorrelationIds() {}

    public static String newId() {
        return UUID.randomUUID().toString();
    }

    public static boolean isValid(String value) {
        return value != null && !value.isBlank() && value.length() <= 128;
    }
}
