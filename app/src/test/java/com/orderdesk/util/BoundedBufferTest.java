package com.orderdesk.util;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class BoundedBufferTest {

    @Test
    void oneProducerOneConsumerThroughCapacityTwo() throws Exception {
        BoundedBuffer<Integer> buf = new BoundedBuffer<>(2);
        long[] sum = {0};
        Thread producer = new Thread(() -> {
            try { for (int i = 1; i <= 1000; i++) buf.put(i); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        Thread consumer = new Thread(() -> {
            try { for (int i = 1; i <= 1000; i++) sum[0] += buf.take(); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        producer.start(); consumer.start();
        producer.join(); consumer.join();

        assertEquals(500500, sum[0]);          // sum of 1..1000
        assertEquals(0, buf.size());
    }

    @Test
    void putOnFullBufferParksUntilTake() throws Exception {
        BoundedBuffer<String> small = new BoundedBuffer<>(1);
        small.put("a");
        Thread putter = new Thread(() -> {
            try { small.put("b"); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        putter.start();
        Thread.sleep(200);

        assertEquals(Thread.State.WAITING, putter.getState());   // which state is a thread in while inside Condition.await()?

        String first = small.take();
        putter.join(1000);
        assertEquals("a", first);
        assertEquals(1, small.size());                      // after take + the unblocked put
    }

    @Test
    void fourProducersOneConsumerLoseNothing() throws Exception {
        BoundedBuffer<Integer> shared = new BoundedBuffer<>(3);
        Set<Integer> seen = Collections.synchronizedSet(new HashSet<>());
        List<Thread> producers = new ArrayList<>();
        for (int p = 0; p < 4; p++) {
            final int base = p * 250;
            Thread t = new Thread(() -> {
                try { for (int i = 1; i <= 250; i++) shared.put(base + i); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            });
            producers.add(t); t.start();
        }
        Thread consumer = new Thread(() -> {
            try { for (int i = 0; i < 1000; i++) seen.add(shared.take()); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
        consumer.start();
        for (Thread t : producers) t.join();
        consumer.join();

        assertEquals(1000, seen.size());
    }
}