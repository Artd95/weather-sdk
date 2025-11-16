package com.example.sdk;

import java.util.LinkedHashMap;
import java.util.Map;

public class LRUCache<K,V> {
    private final int capacity;
    private final LinkedHashMap<K,V> map;

    protected LRUCache(int capacity) {
        this.capacity = capacity;
        this.map = new LinkedHashMap<>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K,V> eldest) {
                return size() > LRUCache.this.capacity;
            }
        };
    }

    protected synchronized V get(K key) {
        return map.get(key);
    }

    protected synchronized void put(K key, V value) {
        map.put(key, value);
    }

    protected synchronized boolean containsKey(K key) {
        return map.containsKey(key);
    }

    protected synchronized void remove(K key) {
        map.remove(key);
    }

    protected synchronized java.util.Set<K> keySet() {
        return new java.util.LinkedHashSet<>(map.keySet());
    }
}
