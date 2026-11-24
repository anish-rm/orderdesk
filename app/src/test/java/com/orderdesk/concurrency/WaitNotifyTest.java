package com.orderdesk.concurrency;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WaitNotifyTest {

    static class BoundedBuffer {
        private final ArrayDeque<Integer> items = new ArrayDeque<>();
        private final int capacity;
        BoundedBuffer(int capacity) { this.capacity = capacity; }

        synchronized void put(int item) throws InterruptedException {
            while (items.size() == capacity) {
                wait();
            }
            items.addLast(item);
            notifyAll();
        }

        synchronized int take() throws InterruptedException {
            while (items.isEmpty()) {
                wait();
            }
            int item = items.removeFirst();
            notifyAll();
            return item;
        }

        synchronized int size() {
            return items.size();
        }
    }

    @Test
    void waitWithoutTheMonitorThrows() {
        Object lock = new Object();
        assertThrows(IllegalMonitorStateException.class, () -> lock.wait());                     // exception class
    }

    @Test
    void waitReleasesTheMonitorAndReacquiresIt() throws InterruptedException {
        Object lock = new Object();
        boolean[] ready = { false };
        Thread waiter = new Thread(() -> {
            synchronized (lock) {
                while (!ready[0]) {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }, "waiter");
        waiter.start();
        Thread.sleep(200);                                             // waiter is now parked inside wait()

        assertEquals(Thread.State.WAITING, waiter.getState());              // state while parked in wait()

        synchronized (lock) {                                          // main takes the monitor the waiter "holds"
            ready[0] = true;
            lock.notifyAll();
            assertEquals(Thread.State.BLOCKED, waiter.getState());          // notified, but main still holds the monitor
        }
        waiter.join();
        assertEquals(Thread.State.TERMINATED, waiter.getState());              // after join()
    }

    @Test
    void boundedBufferDeliversEverythingExactlyOnce() throws InterruptedException {
        BoundedBuffer buffer = new BoundedBuffer(2);
        long[] sum = new long[1];
        Thread producer = new Thread(() -> {
            try {
                for (int i = 0; i < 10_000; i++) buffer.put(i);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 10_000; i++) sum[0] += buffer.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "consumer");
        producer.start();
        consumer.start();
        producer.join();
        consumer.join();

        assertEquals(49995000, sum[0]);                                      // long: 0 + 1 + … + 9999
        assertEquals(0, buffer.size());                               // int
    }
}