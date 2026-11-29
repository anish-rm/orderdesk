package com.orderdesk.concurrency;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/*  PREDICT (fill before running; one value each)
 *  P1  mode=virtual  total=1020  ms              (one number)
 *  P2  mode=virtual  peakPlatformThreads=4    (one number; your Mac's core count is printed as cores=)
 *  P3  mode=virtual  sample=VirtualThread[#1]runnable@ForkJoinPool1-worker1                 (write the whole line as you expect it; # and worker numbers free)
 */
public class VirtualRun {
    static final int TASKS = 10_000;
    static final int SLEEP_MS = 1_000;

    public static void main(String[] args) throws Exception {
        String mode = args.length > 0 ? args[0] : "virtual";
        ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        threads.resetPeakThreadCount();
        int cores = Runtime.getRuntime().availableProcessors();

        ExecutorService exec = switch (mode) {
            case "platform" -> Executors.newCachedThreadPool();              // one platform thread per task (none can be reused: all are asleep)
            case "virtual"  -> Executors.newVirtualThreadPerTaskExecutor();  // one virtual thread per task
            default -> throw new IllegalArgumentException("mode: platform | virtual");
        };

        AtomicReference<String> sample = new AtomicReference<>();           // first task records its Thread.toString()
        int submitted = 0;
        long t0 = System.nanoTime();
        try {
            for (int i = 0; i < TASKS; i++) {
                exec.submit(() -> {
                    sample.compareAndSet(null, Thread.currentThread().toString());
                    Thread.sleep(SLEEP_MS);
                    return null;
                });
                submitted++;
            }
        } catch (OutOfMemoryError e) {                                      // platform mode may hit the OS thread limit
            System.out.println("mode=" + mode + " FAILED after " + submitted + " threads: " + e);
        } finally {
            exec.shutdown();
            exec.awaitTermination(1, TimeUnit.DAYS);                        // main waits here (what close() does)
        }
        long ms = (System.nanoTime() - t0) / 1_000_000;
        System.out.println("mode=" + mode + " cores=" + cores + " tasks=" + TASKS + " submitted=" + submitted + " sleep=" + SLEEP_MS);
        System.out.println("mode=" + mode + " total=" + ms + " ms");
        System.out.println("mode=" + mode + " peakPlatformThreads=" + threads.getPeakThreadCount());
        System.out.println("mode=" + mode + " sample=" + sample.get());
    }
}