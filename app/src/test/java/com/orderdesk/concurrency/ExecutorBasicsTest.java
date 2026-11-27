package com.orderdesk.concurrency;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExecutorBasicsTest {

    /** Hands `tasks` sleeping tasks to the pool, waits for all, returns the distinct worker-thread names that ran them. */
    static Set<String> workerNames(ExecutorService pool, int tasks, long sleepMs) throws InterruptedException {
        Set<String> names = new HashSet<>();
        for (int i = 0; i < tasks; i++) {
            pool.execute(() -> {
                synchronized (names) {                                   // HashSet is not thread-safe
                    names.add(Thread.currentThread().getName());
                }
                try {
                    Thread.sleep(sleepMs);                               // keeps the worker busy so the others can't reuse it
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        return names;
    }

    @Test
    void fixedPoolReusesItsThreadsCachedPoolGrows() throws InterruptedException {
        Set<String> fixedNames = workerNames(Executors.newFixedThreadPool(2), 6, 100);
        assertEquals(2, fixedNames.size());                             // int: distinct threads that ran the 6 tasks

        Set<String> cachedNames = workerNames(Executors.newCachedThreadPool(), 6, 200);
        assertEquals(6, cachedNames.size());                            // int: distinct threads that ran the 6 tasks
    }

    @Test
    void exceptionInSubmittedTaskLivesInTheFuture() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        Callable<Integer> task = () -> {
            throw new IllegalStateException("boom");
        };
        Future<Integer> future = pool.submit(task);
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);                      // the task has certainly run by now

        assertEquals(true, future.isDone());                               // boolean
        ExecutionException ex = assertThrows(ExecutionException.class, () -> future.get());   // exception class thrown by get()
        assertEquals(IllegalStateException.class, ex.getCause().getClass());                // the class of ex.getCause()
        assertEquals("java.lang.IllegalStateException: boom", ex.getMessage());                             // exact String: ExecutionException's own message
    }

    @Test
    void shutdownFinishesTheQueueAndRejectsNewWork() throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(1);
        for (int i = 0; i < 3; i++) {
            pool.execute(() -> {
                try {
                    Thread.sleep(300);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        pool.shutdown();                                                 // task 1 running, tasks 2 and 3 queued

        assertEquals(true, pool.isShutdown());                             // boolean, immediately after shutdown()
        assertEquals(false, pool.isTerminated());                           // boolean, immediately after shutdown()
        assertThrows(RejectedExecutionException.class, () -> pool.execute(() -> {}));            // exception class for a task handed in now

        boolean finished = pool.awaitTermination(5, TimeUnit.SECONDS);
        assertEquals(true, finished);                                      // boolean
        assertEquals(true, pool.isTerminated());                           // boolean, after awaitTermination returned
    }
}