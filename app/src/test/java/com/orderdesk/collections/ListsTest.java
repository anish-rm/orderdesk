package com.orderdesk.collections;

import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ListsTest {
    @Test
    void hierarchyFacts() {
        List<Integer> ids = new ArrayList<>();
        ids.add(5); ids.add(7); ids.add(1);

        ids.remove(1);
        assertEquals(2, ids.size());
        assertEquals(1, ids.get(1));

        ids.remove(Integer.valueOf(1));
        assertEquals(1, ids.size());

        Object m = new HashMap<String, Integer>();
        assertEquals(false, m instanceof Collection);     // true or false
        assertEquals(false, m instanceof Iterable);       // true or false

        List<Integer> evens = new AbstractList<Integer>() {
            @Override public Integer get(int index) { return index * 2; }
            @Override public int size() { return 3; }
        };
        assertEquals("[0, 2, 4]", evens.toString());
        assertThrows(UnsupportedOperationException.class, () -> evens.add(9));    // which exception class — you already use the assertThrows lambda form, so this stays
    }

    static Object sink;

    static long bytesPer(Runnable action) {
        var bean = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
        action.run();
        long before = bean.getCurrentThreadAllocatedBytes();
        for (int i = 0; i < 1000; i++) action.run();
        return (bean.getCurrentThreadAllocatedBytes() - before) / 1000;
    }

    @Test
    void preSizedListSkipsEveryIntermediateArray() {
        long presized = bytesPer(() -> {
            List<Integer> l = new ArrayList<>(100);
            for (int i = 0; i < 100; i++) l.add(i);
            sink = l;
        });
        long grown = bytesPer(() -> {
            List<Integer> l = new ArrayList<>();
            for (int i = 0; i < 100; i++) l.add(i);
            sink = l;
        });
        assertEquals(440, presized);      // 24 + one Object[100]
        assertEquals(1400, grown);         // 24 + Object[10] + Object[15] + Object[22] + Object[33] + Object[49] + Object[73] + Object[109], each rounded to 8
        assertEquals(960, grown - presized);
    }

    static long indexedWalkNanos(List<Integer> list) {
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < list.size(); i++) sum += list.get(i);
        sink = sum;                                       // escape so the loop can't be deleted
        return System.nanoTime() - start;
    }

    @Test
    void indexedWalkIsQuadraticOnLinkedList() {
        List<Integer> array  = new ArrayList<>();
        List<Integer> linked = new LinkedList<>();
        for (int i = 0; i < 50_000; i++) { array.add(i); linked.add(i); }

        indexedWalkNanos(array);                          // warm-up both
        indexedWalkNanos(linked);
        long arrayNanos  = indexedWalkNanos(array);
        long linkedNanos = indexedWalkNanos(linked);
        System.out.println("ArrayList " + arrayNanos / 1_000_000 + " ms, LinkedList " + linkedNanos / 1_000_000 + " ms");

        assertTrue(linkedNanos > arrayNanos * 6);        // ?? = your predicted minimum ratio
    }

    @Test
    void forEachWalkIsLinearOnBoth() {
        List<Integer> linked = new LinkedList<>();
        for (int i = 0; i < 50_000; i++) linked.add(i);

        long start = System.nanoTime();
        long sum = 0;
        for (Integer v : linked) sum += v;                // iterator: one .next per element
        sink = sum;
        long forEachNanos = System.nanoTime() - start;

        assertTrue(forEachNanos < 5000000);                    // ?? = an upper bound in nanoseconds you commit to (hint: 50,000 hops — is it under 50 ms = 50_000_000 ns? under 5 ms?)
    }

    @Test
    void linkedListPaysTwentyFourBytesPerElement() {
        long linked = bytesPer(() -> {
            List<Integer> l = new LinkedList<>();
            for (int i = 0; i < 1000; i++) l.add(i % 100);
            sink = l;
        });
        long array = bytesPer(() -> {
            List<Integer> l = new ArrayList<>(1000);
            for (int i = 0; i < 1000; i++) l.add(i % 100);
            sink = l;
        });
        assertEquals(24032, linked);     // 32 + 1000 × 24
        assertEquals(4040, array);      // 4040
    }
}
