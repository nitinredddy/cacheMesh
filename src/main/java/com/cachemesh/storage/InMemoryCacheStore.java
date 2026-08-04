package com.cachemesh.storage;

import com.cachemesh.api.Cache;
import com.cachemesh.exceptions.InvalidKeyException;
import com.cachemesh.expiration.ExpirationManager;
import com.cachemesh.model.CacheEntry;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCacheStore implements Cache, CacheStore {

    private final ConcurrentHashMap<String, CacheEntry> storage;

    private final ExpirationManager expirationManager;

    public InMemoryCacheStore() {

        storage = new ConcurrentHashMap<>();

        expirationManager = new ExpirationManager(storage);

    }

    @Override
    public void put(String key, byte[] value) {

        validateKey(key);

        if(value == null)
            throw new IllegalArgumentException("Value cannot be null");

        storage.put(
                key,
                new CacheEntry(value)
        );

    }

    @Override
    public void put(
            String key,
            byte[] value,
            long ttlSeconds
    ) {

        validateKey(key);

        if(value == null)
            throw new IllegalArgumentException();

        Instant expireAt =
                Instant.now().plusSeconds(ttlSeconds);

        storage.put(
                key,
                new CacheEntry(value, expireAt)
        );

    }

    @Override
    public Optional<byte[]> get(String key) {

        validateKey(key);

        CacheEntry entry =
                storage.get(key);

        if(entry == null)
            return Optional.empty();

        if(expirationManager.isExpired(entry)) {

            storage.remove(key);

            return Optional.empty();

        }

        return Optional.of(entry.getValue());

    }

    @Override
    public boolean delete(String key) {

        validateKey(key);

        return storage.remove(key)!=null;

    }

    @Override
    public boolean exists(String key) {

        validateKey(key);

        CacheEntry entry =
                storage.get(key);

        if(entry==null)
            return false;

        if(expirationManager.isExpired(entry)) {

            storage.remove(key);

            return false;

        }

        return true;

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

        if(key==null || key.isBlank())
            throw new InvalidKeyException(
                    "Key cannot be null or blank."
            );

    }

}