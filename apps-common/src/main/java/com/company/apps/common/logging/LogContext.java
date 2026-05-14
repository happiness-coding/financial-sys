package com.company.apps.common.logging;

import org.slf4j.MDC;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

public final class LogContext implements AutoCloseable {
    private final Map<String, String> previousValues = new LinkedHashMap<>();

    private LogContext(Object... entries) {
        if (entries.length % 2 != 0) {
            throw new IllegalArgumentException("Log context entries must be key-value pairs");
        }

        for (int i = 0; i < entries.length; i += 2) {
            String key = Objects.requireNonNull(entries[i], "log context key is required").toString();
            Object value = entries[i + 1];
            previousValues.putIfAbsent(key, MDC.get(key));
            if (value == null) {
                MDC.remove(key);
            } else {
                MDC.put(key, value.toString());
            }
        }
    }

    public static LogContext with(Object... entries) {
        return new LogContext(entries);
    }

    @Override
    public void close() {
        previousValues.forEach((key, value) -> {
            if (value == null) {
                MDC.remove(key);
            } else {
                MDC.put(key, value);
            }
        });
    }
}
