package com.cacheMesh;

import com.cacheMesh.api.Cache;
import com.cacheMesh.storage.InMemoryCacheStore;

public class App {

    public static void main(String[] args) {

        Cache cache = new InMemoryCacheStore();

        cache.put("user1", "Nitin".getBytes());

        cache.put("city", "Bangalore".getBytes());

        System.out.println(
                new String(cache.get("user1").orElseThrow())
        );

        System.out.println(
                cache.exists("city")
        );

        cache.delete("city");

        System.out.println(
                cache.exists("city")
        );

        System.out.println(
                cache.size()
        );

        cache.clear();

        System.out.println(
                cache.size()
        );
    }
}