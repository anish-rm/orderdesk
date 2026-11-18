package com.orderdesk.concurrency;

public class RaceRun {
    static class Counter { int count = 0; void increment() { count++; } }

    static Runnable work(Counter counter, int n) {
        return () -> { for (int i = 0; i < n; i++) { counter.increment(); } };
    }

    public static void main(String[] args) throws InterruptedException {
        int n = Integer.parseInt(args[0]);
        Counter counter = new Counter();
        Thread t1 = new Thread(work(counter, n));
        Thread t2 = new Thread(work(counter, n));
        long before = System.nanoTime();
        t1.start(); t2.start();
        t1.join();  t2.join();
        long ms = (System.nanoTime() - before) / 1_000_000;
        System.out.println("n=" + n + " count=" + counter.count + " lost=" + (2L * n - counter.count) + " ms=" + ms);
    }
}