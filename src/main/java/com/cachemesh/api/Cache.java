package com.cachemesh.api;

import java.util.Optional;

public interface Cache {

    void put(String key, byte[] value);

    // New overloaded method
    void put(String key, byte[] value, long ttlSeconds);

    Optional<byte[]> get(String key);

    boolean delete(String key);

    boolean exists(String key);

    int size();

    void clear();
}