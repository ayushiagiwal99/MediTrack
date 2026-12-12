package com.airtribe.meditrack.util;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static volatile IdGenerator instance;
    private final ConcurrentHashMap<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    private IdGenerator() {
    }

    public static IdGenerator getInstance() {
        if (instance == null) {
            synchronized (IdGenerator.class) {
                if (instance == null) {
                    instance = new IdGenerator();
                }
            }
        }
        return instance;
    }

    public String nextId(String prefix) {
        String cleanPrefix = normalizePrefix(prefix);
        int nextNumber = counters
                .computeIfAbsent(cleanPrefix, key -> new AtomicInteger(0))
                .incrementAndGet();
        return String.format("%s-%04d", cleanPrefix, nextNumber);
    }

    public void syncCounter(String prefix, int lastUsedNumber) {
        if (lastUsedNumber <= 0) {
            return;
        }
        String cleanPrefix = normalizePrefix(prefix);
        counters
                .computeIfAbsent(cleanPrefix, key -> new AtomicInteger(0))
                .accumulateAndGet(lastUsedNumber, Math::max);
    }

    public void syncFromId(String id) {
        if (id == null || !id.contains("-")) {
            return;
        }
        int dashIndex = id.lastIndexOf('-');
        String prefix = id.substring(0, dashIndex);
        String numberPart = id.substring(dashIndex + 1);
        try {
            int parsedNumber = Integer.parseInt(numberPart);
            syncCounter(prefix, parsedNumber);
        } catch (NumberFormatException ignored) {
            // Skip IDs with non-numeric suffixes
        }
    }

    private String normalizePrefix(String prefix) {
        Objects.requireNonNull(prefix, "ID prefix must not be null");
        String cleaned = prefix.trim().toUpperCase();
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("ID prefix must not be blank");
        }
        return cleaned;
    }
}