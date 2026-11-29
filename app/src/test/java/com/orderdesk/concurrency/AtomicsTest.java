package com.orderdesk.concurrency;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

import static org.junit.jupiter.api.Assertions.*;

class AtomicsTest {

    static final int THREADS = 4;
    static final int PER_THREAD = 1_000_000;          // 4 × 1 000 000 = 4 000 000 increments in every counter test

    /** Starts THREADS threads running work, joins them all, returns wall time in ms. */
    static long runAll(Runnable work) throws InterruptedException {
        Thread[] ts = new Thread[THREADS];
        long t0 = System.nanoTime();
        for (int i = 0; i < THREADS; i++) {
            ts[i] = new Thread(work);
            ts[i].start();
        }
        for (Thread t : ts) {
            t.join();
        }
        return (System.nanoTime() - t0) / 1_000_000;
    }

    static void log(String line) throws IOException {
        Files.writeString(Path.of("build/d45-counters.txt"), line + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    static class SyncCounter {
        private int count = 0;
        synchronized void increment() { count++; }
        synchronized int count() { return count; }
    }

    @Test
    void compareAndSetWritesOnlyWhenExpectedMatches() {
        AtomicInteger a = new AtomicInteger(5);

        boolean first = a.compareAndSet(5, 6);
        assertEquals(true, first);                        // boolean

        boolean second = a.compareAndSet(5, 7);
        assertEquals(false, second);                       // boolean

        assertEquals(6, a.get());                      // int

        int returnedByGetAndIncrement = a.getAndIncrement();
        assertEquals(6, returnedByGetAndIncrement);    // int
        assertEquals(7, a.get());                      // int

        int returnedByIncrementAndGet = a.incrementAndGet();
        assertEquals(8, returnedByIncrementAndGet);    // int
    }

    @Test
    void threeFixedCountersAreExactAndTimed() throws InterruptedException, IOException {
        SyncCounter sync = new SyncCounter();
        long msSync = runAll(() -> { for (int i = 0; i < PER_THREAD; i++) sync.increment(); });
        assertEquals(4000000, sync.count());                 // int

        AtomicInteger atomic = new AtomicInteger(0);
        long msAtomic = runAll(() -> { for (int i = 0; i < PER_THREAD; i++) atomic.incrementAndGet(); });
        assertEquals(4000000, atomic.get());                 // int

        LongAdder adder = new LongAdder();
        long msAdder = runAll(() -> { for (int i = 0; i < PER_THREAD; i++) adder.increment(); });
        assertEquals(4000000L, adder.sum());                  // long  (write it as a long literal, e.g. 123L)

        long snapshot = adder.sumThenReset();
        assertEquals(4000000L, snapshot);                     // long
        assertEquals(0L, adder.sum());                  // long
        assertEquals(0L, adder.intValue());             // int

        log("synchronized " + msSync + " ms, AtomicInteger " + msAtomic + " ms, LongAdder " + msAdder + " ms"
                + " (4 threads x 1M, " + Runtime.getRuntime().availableProcessors() + " cores)");
    }

    @Test
    void mergeCountsExactlyAndNullRemoves() throws InterruptedException {
        String[] skus = {"A1", "B2", "C3", "D4"};
        Map<String, Integer> sold = new ConcurrentHashMap<>();

        runAll(() -> {                                              // each thread: 250 000 rounds, one sale of EACH sku per round
            for (int i = 0; i < 250_000; i++) {
                for (String sku : skus) {
                    sold.merge(sku, 1, (oldValue, one) -> oldValue + one);
                }
            }
        });
        assertEquals(1000000, sold.get("A1"));               // Integer
        assertEquals(4, sold.size());                  // int

        Integer afterRemove = sold.computeIfPresent("A1", (k, v) -> null);
        assertEquals(null, afterRemove);                  // Integer (or null)
        assertEquals(false, sold.containsKey("A1"));       // boolean
        assertEquals(3, sold.size());                  // int

        Integer afterMergeOnAbsent = sold.merge("A1", 7, (oldValue, seven) -> oldValue + seven);
        assertEquals(7, afterMergeOnAbsent);           // Integer — key was absent when merge ran

        assertThrows(NullPointerException.class, () -> sold.put("B2", null));   // exception class

        assertEquals(null, sold.get("ZZ"));               // Integer (or null)

        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        AtomicInteger next = new AtomicInteger(0);
        runAll(() -> { for (int i = 0; i < 250_000; i++) ids.add(next.getAndIncrement()); });
        assertEquals(1_000_000, ids.size());                   // int
    }
}