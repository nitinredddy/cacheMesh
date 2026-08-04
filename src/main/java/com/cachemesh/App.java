package com.cachemesh;

import com.cachemesh.api.Cache;
import com.cachemesh.storage.InMemoryCacheStore;

public class App {

    public static void main(String[] args) throws Exception {

        Cache cache = new InMemoryCacheStore();

        cache.put("otp", "123456".getBytes(), 5);

        System.out.println("Immediately after insert:");
        System.out.println(cache.exists("otp"));

        Thread.sleep(3000);

        System.out.println("After 3 seconds:");
        System.out.println(cache.exists("otp"));

        Thread.sleep(3000);

        System.out.println("After 6 seconds:");
        System.out.println(cache.exists("otp"));

        System.exit(0);
    }
}