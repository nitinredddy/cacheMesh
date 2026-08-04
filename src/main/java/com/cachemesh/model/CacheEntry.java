package com.cachemesh.model;

import java.time.Instant;
import java.util.Arrays;

public final class CacheEntry {

    private final byte[] value;

    private final Instant createdAt;

    private final Instant updatedAt;

    private final Instant expireAt;

    // Never expires
    public CacheEntry(byte[] value) {
        this(value, null);
    }

    public CacheEntry(byte[] value, Instant expireAt) {

        this.value = Arrays.copyOf(value, value.length);

        this.createdAt = Instant.now();

        this.updatedAt = Instant.now();

        this.expireAt = expireAt;
    }

    public byte[] getValue() {
        return Arrays.copyOf(value, value.length);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getExpireAt() {
        return expireAt;
    }

    public boolean hasExpired() {

        if(expireAt == null)
            return false;

        return Instant.now().isAfter(expireAt);
    }
}