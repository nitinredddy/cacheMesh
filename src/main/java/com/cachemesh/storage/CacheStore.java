package com.cachemesh.storage;

import java.util.Optional;

public interface CacheStore {
    void put(String key, byte[] value);

    Optional<byte[]> get(String key);

    boolean delete(String key);

    boolean containsKey(String key);

    int size();

    void clear();
}
