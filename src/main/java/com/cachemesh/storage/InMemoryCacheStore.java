package com.cacheMesh.storage;

import com.cacheMesh.api.Cache;
import com.cacheMesh.exceptions.InvalidKeyExceptions;
import com.cacheMesh.model.CacheEntry;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCacheStore implements Cache, CacheStore {

    private final ConcurrentHashMap<String, CacheEntry> storage;

    public InMemoryCacheStore() {
        storage = new ConcurrentHashMap<>();
    }

    @Override
    public void put(String key, byte[] value) {

        validateKey(key);

        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        storage.put(key, new CacheEntry(value));
    }

    @Override
    public Optional<byte[]> get(String key) {

        validateKey(key);

        CacheEntry entry = storage.get(key);

        if (entry == null) {
            return Optional.empty();
        }

        return Optional.of(entry.getValue());
    }

    @Override
    public boolean delete(String key) {

        validateKey(key);

        return storage.remove(key) != null;
    }

    @Override
    public boolean exists(String key) {

        validateKey(key);

        return storage.containsKey(key);
    }

    @Override
    public int size() {
        return storage.size();
    }

    @Override
    public void clear() {
        storage.clear();
    }

    private void validateKey(String key) {

        if (key == null || key.isBlank()) {
            throw new InvalidKeyExceptions("Key cannot be null or blank.");
        }
    }
}