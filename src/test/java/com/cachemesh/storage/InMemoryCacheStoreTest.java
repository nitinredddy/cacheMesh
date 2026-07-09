package com.cachemesh.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

final class InMemoryCacheStoreTest {
    @Test
    void putStoresValueByKey() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        store.put("user:1", bytes("alice"));

        assertArrayEquals(bytes("alice"), store.get("user:1").orElseThrow());
        assertTrue(store.containsKey("user:1"));
        assertEquals(1, store.size());
    }

    @Test
    void getReturnsEmptyWhenKeyDoesNotExist() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        Optional<byte[]> value = store.get("missing");

        assertTrue(value.isEmpty());
    }

    @Test
    void putReplacesExistingValue() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        store.put("session", bytes("old"));
        store.put("session", bytes("new"));

        assertArrayEquals(bytes("new"), store.get("session").orElseThrow());
        assertEquals(1, store.size());
    }

    @Test
    void putAllowsEmptyValues() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        store.put("empty", new byte[0]);

        assertArrayEquals(new byte[0], store.get("empty").orElseThrow());
    }

    @Test
    void replacingValuePreservesCreationTimeAndUpdatesModificationTime() {
        MutableClock clock = new MutableClock(Instant.parse("2026-07-10T00:00:00Z"));
        InMemoryCacheStore store = new InMemoryCacheStore(clock);

        store.put("key", bytes("old"));
        CacheEntry original = store.entrySnapshot("key");
        clock.setInstant(Instant.parse("2026-07-10T00:00:01Z"));
        store.put("key", bytes("new"));
        CacheEntry replaced = store.entrySnapshot("key");

        assertEquals(original.createdAt(), original.updatedAt());
        assertEquals(original.createdAt(), replaced.createdAt());
        assertEquals(Instant.parse("2026-07-10T00:00:01Z"), replaced.updatedAt());
    }

    @Test
    void deleteRemovesExistingKey() {
        InMemoryCacheStore store = new InMemoryCacheStore();
        store.put("cart", bytes("items"));

        assertTrue(store.delete("cart"));

        assertFalse(store.containsKey("cart"));
        assertTrue(store.get("cart").isEmpty());
        assertEquals(0, store.size());
    }

    @Test
    void deleteReturnsFalseWhenKeyDoesNotExist() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        assertFalse(store.delete("missing"));
    }

    @Test
    void clearRemovesAllEntries() {
        InMemoryCacheStore store = new InMemoryCacheStore();
        store.put("one", bytes("1"));
        store.put("two", bytes("2"));

        store.clear();

        assertEquals(0, store.size());
        assertTrue(store.get("one").isEmpty());
        assertTrue(store.get("two").isEmpty());
    }

    @Test
    void valuesAreDefensivelyCopiedOnWriteAndRead() {
        InMemoryCacheStore store = new InMemoryCacheStore();
        byte[] original = bytes("abc");

        store.put("safe", original);
        original[0] = 'z';
        byte[] fetched = store.get("safe").orElseThrow();
        fetched[1] = 'y';

        assertArrayEquals(bytes("abc"), store.get("safe").orElseThrow());
    }

    @Test
    void rejectsInvalidInput() {
        InMemoryCacheStore store = new InMemoryCacheStore();

        assertThrows(NullPointerException.class, () -> store.put(null, bytes("value")));
        assertThrows(IllegalArgumentException.class, () -> store.put(" ", bytes("value")));
        assertThrows(NullPointerException.class, () -> store.put("key", null));
        assertThrows(NullPointerException.class, () -> store.get(null));
        assertThrows(IllegalArgumentException.class, () -> store.delete(""));
    }

    @Test
    void supportsConcurrentWritesAndReads() throws Exception {
        InMemoryCacheStore store = new InMemoryCacheStore();
        int threadCount = 8;
        int writesPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int threadIndex = 0; threadIndex < threadCount; threadIndex++) {
            int currentThread = threadIndex;
            futures.add(executor.submit(() -> {
                await(start);
                for (int i = 0; i < writesPerThread; i++) {
                    String key = "thread:" + currentThread + ":key:" + i;
                    store.put(key, bytes("value:" + i));
                    assertTrue(store.get(key).isPresent());
                }
            }));
        }

        start.countDown();
        for (Future<?> future : futures) {
            future.get();
        }
        executor.shutdown();

        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
        assertEquals(threadCount * writesPerThread, store.size());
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

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }

        private void setInstant(Instant instant) {
            this.instant = instant;
        }
    }
}
