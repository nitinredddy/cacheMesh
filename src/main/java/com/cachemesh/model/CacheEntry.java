package com.cacheMesh.model;

import java.time.Instant;
import java.util.Arrays;

public final class CacheEntry {

    private final byte[] value;

    private final Instant createdAt;

    private final Instant updatedAt;

    public CacheEntry(byte[] value) {

        this.value = Arrays.copyOf(value, value.length);

        this.createdAt = Instant.now();

        this.updatedAt = Instant.now();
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
}