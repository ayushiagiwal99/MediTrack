package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static volatile IdGenerator instance;
    private final AtomicInteger counter = new AtomicInteger(1000);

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
        String cleanPrefix = prefix.trim().toUpperCase();
        return cleanPrefix + "-" + counter.incrementAndGet();
    }

    // todo
    public void syncCounter(int lastUsedNumber) {
        counter.accumulateAndGet(lastUsedNumber, Math::max);
    }
}