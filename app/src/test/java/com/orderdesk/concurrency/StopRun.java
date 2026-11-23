package com.orderdesk.concurrency;

public class StopRun {
    static volatile boolean stop = false;                 // run 1 and 2: NOT volatile; run 3: volatile

    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> {
            long spins = 0;
            while (!stop) { spins++; }
            System.out.println("worker saw stop after " + spins + " spins");
        });
        worker.start();
        Thread.sleep(200);
        stop = true;
        System.out.println("main set stop = true");
        worker.join(3000);
        System.out.println("worker alive after 3 s wait: " + worker.isAlive());
        System.exit(0);
    }
}