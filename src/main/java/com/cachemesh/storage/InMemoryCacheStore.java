package com.cachemesh.storage;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class InMemoryCacheStore implements CacheStore {
    private final ConcurrentMap<String, CacheEntry> entries;
    private final Clock clock;

    public InMemoryCacheStore() {
        this(Clock.systemUTC());
    }

    public InMemoryCacheStore(Clock clock) {
        this.entries = new ConcurrentHashMap<>();
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public void put(String key, byte[] value) {
        String validatedKey = validateKey(key);
        Objects.requireNonNull(value, "value must not be null");
        Instant now = clock.instant();

        entries.compute(validatedKey, (ignored, existing) -> {
            if (existing == null) {
                return CacheEntry.create(validatedKey, value, now);
            }

            return existing.replaceValue(value, now);
        });
    }

    @Override
    public Optional<byte[]> get(String key) {
        CacheEntry entry = entries.get(validateKey(key));
        if (entry == null) {
            return Optional.empty();
        }

        return Optional.of(entry.value());
    }

    @Override
    public boolean delete(String key) {
        return entries.remove(validateKey(key)) != null;
    }

    @Override
    public boolean containsKey(String key) {
        return entries.containsKey(validateKey(key));
    }

    @Override
    public int size() {
        return entries.size();
    }

    @Override
    public void clear() {
        entries.clear();
    }

    CacheEntry entrySnapshot(String key) {
        return entries.get(validateKey(key));
    }

    private static String validateKey(String key) {
        Objects.requireNonNull(key, "key must not be null");
        if (key.isBlank()) {
            throw new IllegalArgumentException("key must not be blank");
        }

        return key;
    }
}
