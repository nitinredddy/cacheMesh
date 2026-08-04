package com.cachemesh.expiration;

import com.cachemesh.model.CacheEntry;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExpirationManager {

    private final ConcurrentHashMap<String, CacheEntry> storage;

    private final ScheduledExecutorService scheduler;

    public ExpirationManager(
            ConcurrentHashMap<String, CacheEntry> storage
    ) {

        this.storage = storage;

        scheduler = Executors.newSingleThreadScheduledExecutor();

        start();
    }

    private void start() {

        scheduler.scheduleAtFixedRate(
                this::cleanup,
                5,
                5,
                TimeUnit.SECONDS
        );

    }

    public void stop() {
        scheduler.shutdown();
    }

    public boolean isExpired(CacheEntry entry) {

        if(entry == null)
            return false;

        return entry.hasExpired();
    }

    private void cleanup() {

        Iterator<Map.Entry<String, CacheEntry>> iterator =
                storage.entrySet().iterator();

        while(iterator.hasNext()) {

            Map.Entry<String, CacheEntry> current =
                    iterator.next();

            if(current.getValue().hasExpired()) {

                storage.remove(current.getKey());

            }

        }

    }

}