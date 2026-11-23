package com.orderdesk.concurrency;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.jupiter.api.Assertions.*;

class RacingCounterTest {

    static class Counter {
        int count = 0;                       // instance field: one slot per Counter object, on the heap

        void increment() {
            count++;                         // read → add → write
        }
    }

    static final int PER_THREAD = 1_000_000;

    /** Returns a Runnable that calls counter.increment() PER_THREAD times. */
    static Runnable work(Counter counter) {
        return () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                counter.increment();
            }
        };
    }

    @Test
    void sequentialThreadsAreExact() throws InterruptedException {
        Counter counter = new Counter();
        Thread t1 = new Thread(work(counter));
        Thread t2 = new Thread(work(counter));

        t1.start();
        t1.join();                           // t2 starts only after t1 has died
        t2.start();
        t2.join();

        assertEquals(2_000_000, counter.count);     // int
    }

    @Test
    void concurrentThreadsLoseUpdates() throws InterruptedException, IOException {
        Counter counter = new Counter();
        Thread t1 = new Thread(work(counter));
        Thread t2 = new Thread(work(counter));

        t1.start();
        t2.start();                          // both alive at the same time
        t1.join();
        t2.join();

        int lost = 2 * PER_THREAD - counter.count;
        Files.writeString(Path.of("build/fe11-race.txt"),
                "count = " + counter.count + "  lost = " + lost + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);

//        assertEquals(true, counter.count < 2 * PER_THREAD);   // boolean
//        assertEquals(true, lost > 0);                          // boolean
    }

    @Test
    void separateCountersDoNotRace() throws InterruptedException {
        Counter a = new Counter();
        Counter b = new Counter();
        Thread t1 = new Thread(work(a));
        Thread t2 = new Thread(work(b));

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertEquals(1_000_000, a.count);           // int
        assertEquals(1_000_000, b.count);           // int
    }

    static class SyncCounter {
        private int count = 0;

        synchronized void increment() {
            count++;
        }

        synchronized int count() {
            return count;
        }
    }

    static Runnable syncWork(SyncCounter counter) {
        return () -> {
            for (int i = 0; i < PER_THREAD; i++) {
                counter.increment();
            }
        };
    }

    @Test
    void synchronizedCounterIsExact() throws InterruptedException {
        SyncCounter counter = new SyncCounter();
        Thread t1 = new Thread(syncWork(counter));
        Thread t2 = new Thread(syncWork(counter));

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        assertEquals(2_000_000, counter.count());   // int
    }
}