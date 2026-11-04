package com.orderdesk.collections;

import com.orderdesk.catalog.Product;
import com.orderdesk.catalog.Sku;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class MapsTest {

    // ---------- scaffolding ----------

    static final class BadKey {                                   // constant hash, NOT Comparable
        final int id;
        BadKey(int id) { this.id = id; }
        @Override public boolean equals(Object o) { return o instanceof BadKey b && b.id == id; }
        @Override public int hashCode() { return 42; }
    }

    static final class BadComparableKey implements Comparable<BadComparableKey> {   // constant hash, orderable
        final int id;
        BadComparableKey(int id) { this.id = id; }
        @Override public boolean equals(Object o) { return o instanceof BadComparableKey b && b.id == id; }
        @Override public int hashCode() { return 42; }
        @Override public int compareTo(BadComparableKey o) { return Integer.compare(id, o.id); }
    }

    static Object sink;

    static long bytesPer(Runnable action) {
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        action.run();
        long before = bean.getCurrentThreadAllocatedBytes();
        for (int i = 0; i < 1000; i++) action.run();
        return (bean.getCurrentThreadAllocatedBytes() - before) / 1000;
    }

    static final Integer[] KEYS = new Integer[1000];
    static { for (int i = 0; i < 1000; i++) KEYS[i] = Integer.valueOf(i); }   // built once, outside any measurement

    static long badGetsNanos(Map<BadKey, Integer> map) {
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < 10_000; i++) sum += map.get(new BadKey(i));
        sink = sum;
        return System.nanoTime() - start;
    }

    static long goodGetsNanos(Map<BadComparableKey, Integer> map) {
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < 10_000; i++) sum += map.get(new BadComparableKey(i));
        sink = sum;
        return System.nanoTime() - start;
    }

    // ---------- Test 1 ----------

    @Test
    void collidingKeysAreLinearUnlessComparable() {
        Map<BadKey, Integer> bad = new HashMap<>();
        Map<BadComparableKey, Integer> good = new HashMap<>();
        for (int i = 0; i < 10_000; i++) {
            bad.put(new BadKey(i), i);
            good.put(new BadComparableKey(i), i);
        }
        assertEquals(10_000, bad.size());
        assertEquals(10_000, good.size());

        badGetsNanos(bad);                                  // warm-up, untimed
        goodGetsNanos(good);
        long badNanos  = badGetsNanos(bad);
        long goodNanos = goodGetsNanos(good);
        System.out.println("BadKey " + badNanos / 1_000_000 + " ms, BadComparableKey " + goodNanos / 1_000_000 + " ms");

        assertTrue(badNanos > goodNanos * Math.log(10000));              // ?? = your minimum ratio: O(n) tree scan vs ~14 compares per get
    }

    // ---------- Test 2 ----------

    @Test
    void defaultSizedMapPaysForEveryIntermediateTable() {
        long grown = bytesPer(() -> {
            Map<Integer, Integer> m = new HashMap<>();
            for (Integer k : KEYS) m.put(k, k);
            sink = m;
        });
        long sized = bytesPer(() -> {
            Map<Integer, Integer> m = HashMap.newHashMap(1000);
            for (Integer k : KEYS) m.put(k, k);
            sink = m;
        });

        assertEquals(48496, grown);   // 48 HashMap + 32000 (1000 × Node 32) + tables 80+144+272+528+1040+2064+4112+8208
        assertEquals(40256, sized);   // 48 + 32000 + one Node[2048] = 8208

        int resizes = 8;                                   // ?? = how many resizes the default map did for 1000 entries (threshold table, M2 Step 4)
        long intermediateTables = 8240;                       // ?? = bytes of the arrays that became garbage = sum of the first `resizes` arrays in the comment above
        assertEquals(intermediateTables, grown - sized);
        assertEquals(8, resizes);                       // tables 16..2048 = 8 arrays in total
    }

    // ---------- Test 3 ----------

    @Test
    void skuIsNowComparableSoTreeMapSortsTheCatalog() {
        TreeMap<Sku, Product> bySku = new TreeMap<>();
        Product widget = new Product("WIDGET-1", "Widget", 500);
        Product anvil  = new Product("anvil-9", "Anvil", 9000);
        Product bolt   = new Product("Bolt-2", "Bolt", 25);
        bySku.put(widget.sku(), widget);
        bySku.put(anvil.sku(), anvil);
        bySku.put(bolt.sku(), bolt);

        assertEquals("ANVIL-9", bySku.firstKey().code());                        // ?? remember the compact ctor upper-cases
        assertEquals("WIDGET-1", bySku.lastKey().code());
        assertEquals("WIDGET-1", bySku.ceilingKey(Sku.of("C")).code());           // ?? smallest key >= "C"
        assertEquals(1, bySku.headMap(Sku.of("BOLT-2")).size());           // ?? keys strictly below BOLT-2

        Map<Sku, Integer> stock = new HashMap<>();
        assertEquals(null, stock.putIfAbsent(Sku.of("widget-1"), 10));        // ?? null or a number
        assertEquals(10, stock.putIfAbsent(Sku.of("WIDGET-1"), 99));        // ??
        assertEquals(0, stock.getOrDefault(Sku.of("ANVIL-9"), 0));         // ??
        assertEquals(1, stock.size());                                     // ??

        assertEquals(3, new TreeSet<>(bySku.keySet()).size());             // ?? compareTo consistent with equals → same count as the map
    }
}