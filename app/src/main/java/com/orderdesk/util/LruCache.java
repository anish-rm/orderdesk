package com.orderdesk.util;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LruCache<K,V> {
    private final LinkedHashMap<K,V> lruCache;
    public LruCache(int capacity){
        lruCache = new LinkedHashMap<K,V>(capacity, 0.75f, true){
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }

    public void put(K key, V value){
        lruCache.put(key,value);
    }

    public V get(K key){
        return lruCache.get(key);
    }

    public int size(){
        return lruCache.size();
    }

    public List<K> keysOldestFirst(){
        return lruCache.keySet().stream()
                .toList();
    }
}
