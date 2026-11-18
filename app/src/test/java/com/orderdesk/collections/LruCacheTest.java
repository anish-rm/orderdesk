package com.orderdesk.collections;

import com.orderdesk.util.LruCache;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LruCacheTest {

    @Test
    void evictsLeastRecentlyUsedOnPut() {
        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("c", 3);                       // capacity 2 → one eviction

        assertEquals(2, cache.size());          // int
        assertEquals(null, cache.get("a"));        // Integer or null
        assertEquals(List.of("b","c"), cache.keysOldestFirst());
    }

    @Test
    void getCountsAsUse() {
        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.get("a");                          // "a" is now the most recently used
        cache.put("c", 3);                       // evicts ??

        assertEquals(null, cache.get("b"));        // Integer or null
        assertEquals(List.of("a","c"), cache.keysOldestFirst());
    }

    @Test
    void putOfExistingKeyCountsAsUse() {
        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.put("a", 10);                      // update, not insert
        cache.put("c", 3);

        assertEquals(2, cache.size());          // int
        assertEquals(List.of("a","c"), cache.keysOldestFirst());
        assertEquals(10, cache.get("a"));        // Integer or null
    }
}