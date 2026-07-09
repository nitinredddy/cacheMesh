package com.cachemesh.storage;

import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;

/**
 * Immutable value stored by the local cache engine.
 */
public final class CacheEntry {
    private final String key;
    private final byte[] value;
    private final Instant createdAt;
    private final Instant updatedAt;

    private CacheEntry(String key, byte[] value, Instant createdAt, Instant updatedAt) {
        this.key = Objects.requireNonNull(key, "key must not be null");
        this.value = Arrays.copyOf(Objects.requireNonNull(value, "value must not be null"), value.length);
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    public static CacheEntry create(String key, byte[] value, Instant now) {
        return new CacheEntry(key, value, now, now);
    }

    public CacheEntry replaceValue(byte[] newValue, Instant now) {
        return new CacheEntry(key, newValue, createdAt, now);
    }

    public String key() {
        return key;
    }

    public byte[] value() {
        return Arrays.copyOf(value, value.length);
    }

    public int valueSizeBytes() {
        return value.length;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
