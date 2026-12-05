package com.airtribe.meditrack.util;

import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static final AtomicInteger COUNTER = new AtomicInteger(1000);

    private IdGenerator() {
    }

    public static String nextId(String prefix) {
        String cleanPrefix = prefix.toUpperCase();
        return cleanPrefix + "-" + COUNTER.incrementAndGet();
    }
}
