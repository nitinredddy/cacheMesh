package com.cachemesh.storage;

import java.nio.charset.StandardCharsets;

public final class InMemoryCacheStoreBenchmark {
    private static final int WARMUP_OPERATIONS = 10_000;
    private static final int MEASURED_OPERATIONS = 100_000;

    private InMemoryCacheStoreBenchmark() {
    }

    public static void main(String[] args) {
        InMemoryCacheStore store = new InMemoryCacheStore();
        byte[] value = "benchmark-value".getBytes(StandardCharsets.UTF_8);

        for (int i = 0; i < WARMUP_OPERATIONS; i++) {
            String key = "warmup:" + i;
            store.put(key, value);
            store.get(key);
        }

        long putStarted = System.nanoTime();
        for (int i = 0; i < MEASURED_OPERATIONS; i++) {
            store.put("key:" + i, value);
        }
        long putElapsedNanos = System.nanoTime() - putStarted;

        long getStarted = System.nanoTime();
        int hits = 0;
        for (int i = 0; i < MEASURED_OPERATIONS; i++) {
            if (store.get("key:" + i).isPresent()) {
                hits++;
            }
        }
        long getElapsedNanos = System.nanoTime() - getStarted;

        System.out.println("operation,operations,total_ms,average_ns,ops_per_second,hits");
        printResult("PUT", MEASURED_OPERATIONS, putElapsedNanos, 0);
        printResult("GET", MEASURED_OPERATIONS, getElapsedNanos, hits);
    }

    private static void printResult(String operation, int operations, long elapsedNanos, int hits) {
        double totalMillis = elapsedNanos / 1_000_000.0;
        long averageNanos = elapsedNanos / operations;
        long operationsPerSecond = Math.round(operations / (elapsedNanos / 1_000_000_000.0));
        System.out.printf(
                "%s,%d,%.3f,%d,%d,%d%n",
                operation,
                operations,
                totalMillis,
                averageNanos,
                operationsPerSecond,
                hits);
    }
}
