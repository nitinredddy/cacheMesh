package com.cachemesh.storage;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class InMemoryCacheStoreLocalTest {
    private InMemoryCacheStoreLocalTest() {
    }

    public static void main(String[] args) throws Exception {
        putStoresValueByKey();
        getReturnsEmptyWhenKeyDoesNotExist();
        putReplacesExistingValue();
        putAllowsEmptyValues();
        deleteRemovesExistingKey();
        deleteReturnsFalseWhenKeyDoesNotExist();
        clearRemovesAllEntries();
        valuesAreDefensivelyCopiedOnWriteAndRead();
        rejectsInvalidInput();
        supportsConcurrentWritesAndReads();
        System.out.println("Local storage tests passed.");
    }

    private static void putStoresValueByKey() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        store.put("user:1", bytes("alice"));

        assertArrayEquals(bytes("alice"), store.get("user:1").orElseThrow());
        assertTrue(store.containsKey("user:1"), "expected key to exist");
        assertEquals(1, store.size(), "expected one entry");
    }

    private static void getReturnsEmptyWhenKeyDoesNotExist() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        Optional<byte[]> value = store.get("missing");

        assertTrue(value.isEmpty(), "expected empty optional for missing key");
    }

    private static void putReplacesExistingValue() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        store.put("session", bytes("old"));
        store.put("session", bytes("new"));

        assertArrayEquals(bytes("new"), store.get("session").orElseThrow());
        assertEquals(1, store.size(), "replacement must not grow store");
    }

    private static void putAllowsEmptyValues() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        store.put("empty", new byte[0]);

        assertArrayEquals(new byte[0], store.get("empty").orElseThrow());
    }

    private static void deleteRemovesExistingKey() {
        InMemoryCacheStore store = new InMemoryCacheStore();
        store.put("cart", bytes("items"));

        assertTrue(store.delete("cart"), "delete should report existing key");

        assertFalse(store.containsKey("cart"), "deleted key should not exist");
        assertTrue(store.get("cart").isEmpty(), "deleted key should not be readable");
        assertEquals(0, store.size(), "deleted key should reduce size");
    }

    private static void deleteReturnsFalseWhenKeyDoesNotExist() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        assertFalse(store.delete("missing"), "missing key delete should return false");
    }

    private static void clearRemovesAllEntries() {
        InMemoryCacheStore store = new InMemoryCacheStore();
        store.put("one", bytes("1"));
        store.put("two", bytes("2"));

        store.clear();

        assertEquals(0, store.size(), "clear should remove all entries");
        assertTrue(store.get("one").isEmpty(), "first key should be removed");
        assertTrue(store.get("two").isEmpty(), "second key should be removed");
    }

    private static void valuesAreDefensivelyCopiedOnWriteAndRead() {
        InMemoryCacheStore store = new InMemoryCacheStore();
        byte[] original = bytes("abc");

        store.put("safe", original);
        original[0] = 'z';
        byte[] fetched = store.get("safe").orElseThrow();
        fetched[1] = 'y';

        assertArrayEquals(bytes("abc"), store.get("safe").orElseThrow());
    }

    private static void rejectsInvalidInput() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        assertThrows(NullPointerException.class, () -> store.put(null, bytes("value")));
        assertThrows(IllegalArgumentException.class, () -> store.put(" ", bytes("value")));
        assertThrows(NullPointerException.class, () -> store.put("key", null));
        assertThrows(NullPointerException.class, () -> store.get(null));
        assertThrows(IllegalArgumentException.class, () -> store.delete(""));
    }

    private static void supportsConcurrentWritesAndReads() throws Exception {
        InMemoryCacheStore store = new InMemoryCacheStore();
        int threadCount = 8;
        int writesPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        Future<?>[] futures = new Future<?>[threadCount];

        for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
            int currentThread = threadIndex;
            futures[threadIndex] = executor.submit(() -> {
                await(start);
                for (int i = 0; i < writesPerThread; i++) {
                    String key = "thread:" + currentThread + ":key:" + i;
                    store.put(key, bytes("value:" + i));
                    assertTrue(store.get(key).isPresent(), "expected value after write");
                }
            });
        }

        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        executor.shutdown();

        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS), "concurrent writes timed out");
        assertEquals(threadCount * writesPerThread, store.size(), "unexpected concurrent store size");
    }

    private static byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for test start", e);
        }
    }

    private static void assertArrayEquals(byte[] expected, byte[] actual) {
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError("expected " + Arrays.toString(expected) + " but got " + Arrays.toString(actual));
        }
    }

    private static void assertEquals(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + ": expected " + expected + " but got " + actual);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertFalse(boolean condition, String message) {
        if (condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable action) {
        try {
            action.run();
        } catch (Throwable actual) {
            if (expectedType.isInstance(actual)) {
                return;
            }

            throw new AssertionError("expected " + expectedType.getName() + " but got " + actual.getClass().getName(), actual);
        }

        throw new AssertionError("expected exception " + expectedType.getName());
    }
}
