package com.orderdesk.concurrency;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.*;

class CompletableFutureTest {

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { throw new RuntimeException(e); }
    }

    // pretend remote calls: each returns a future because it runs elsewhere
    static CompletableFuture<String> findCustomer(String orderId) {
        return CompletableFuture.supplyAsync(() -> { sleep(50); return "cust-7"; });
    }
    static CompletableFuture<Integer> creditLimitCents(String customerId) {
        return CompletableFuture.supplyAsync(() -> { sleep(50); return 50_000; });
    }
    static int fetchStock(String sku) {
        throw new IllegalStateException("inventory service down");
    }

    @Test
    void whichThreadRunsAStage() {
        String testThread = Thread.currentThread().getName();
        String[] seen = new String[1];                       // the stage writes the name of the thread it ran on here

        CompletableFuture<Integer> full = CompletableFuture.completedFuture(10);
        CompletableFuture<Integer> tripled = full.thenApply(x -> {
            seen[0] = Thread.currentThread().getName();
            return x * 3;
        });
        assertEquals(true, tripled.isDone());                  // boolean — right after thenApply, no join yet
        assertEquals(true, testThread.equals(seen[0]));        // boolean — did the stage run on the test thread?
        assertEquals(30, tripled.join());                    // int

        CompletableFuture<Integer> slow = CompletableFuture.supplyAsync(() -> { sleep(200); return 10; });
        CompletableFuture<Integer> doubled = slow.thenApply(x -> {
            seen[0] = Thread.currentThread().getName();
            return x * 2;
        });
        assertEquals(false, doubled.isDone());                  // boolean — right after thenApply
        assertEquals(20, doubled.join());                    // int
        assertEquals(true, seen[0].startsWith("ForkJoinPool.commonPool-worker"));   // boolean
        assertEquals(true, slow.isDone());                     // boolean — after doubled.join() returned

        CompletableFuture<Integer> manual = new CompletableFuture<>();
        assertEquals(true, manual.complete(1));                // boolean
        assertEquals(false, manual.complete(2));                // boolean
        assertEquals(1, manual.join());                     // int
    }

    @Test
    void composeFlattensCombineWaitsForBoth() throws IOException {
        CompletableFuture<CompletableFuture<Integer>> nested =
                findCustomer("o-1").thenApply(id -> creditLimitCents(id));
        assertEquals(50000, nested.join().join());              // int

        CompletableFuture<Integer> flat =
                findCustomer("o-1").thenCompose(id -> creditLimitCents(id));
        assertEquals(50000, flat.join());                       // int

        CompletableFuture<Integer> total = CompletableFuture.supplyAsync(() -> 12_345);
        CompletableFuture<Boolean> approved = flat.thenCombine(total, (lim, tot) -> tot <= lim);
        assertEquals(true, approved.join());                   // boolean

        CompletableFuture<String> a = CompletableFuture.supplyAsync(() -> { sleep(300); return "A"; });
        CompletableFuture<String> b = CompletableFuture.supplyAsync(() -> { sleep(100); return "B"; });
        long t0 = System.nanoTime();
        String both = a.thenCombine(b, (x, y) -> x + y).join();
        long ms = (System.nanoTime() - t0) / 1_000_000;
        assertEquals("AB", both);                              // String
        assertTrue(ms < 380, "thenCombine should wait for the slower one, not the sum");
        Files.writeString(Path.of("build/d46-cf.txt"),
                "thenCombine of 300 ms + 100 ms took " + ms + " ms" + System.lineSeparator(),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    @Test
    void failureFlowsDownTheChain() throws Exception {
        CompletableFuture<Integer> stock = CompletableFuture.supplyAsync(() -> fetchStock("A-1"));
        CompletableFuture<Integer> doubled = stock.thenApply(x -> x * 2);
        sleep(100);
        assertEquals(true, doubled.isDone());                  // boolean
        assertEquals(true, doubled.isCompletedExceptionally()); // boolean

        CompletionException fromJoin = assertThrows(CompletionException.class, doubled::join);   // exception class
        assertEquals(IllegalStateException.class, fromJoin.getCause().getClass());                 // exception class

        ExecutionException fromGet = assertThrows(ExecutionException.class, doubled::get);      // exception class
        assertEquals("inventory service down", fromGet.getCause().getMessage());                      // String

        assertEquals(0, doubled.exceptionally(ex -> 0).join());                                   // int
        assertEquals(5, CompletableFuture.completedFuture(5).exceptionally(ex -> 0).join());     // int

        assertEquals("failed", doubled.handle((v, ex) -> ex == null ? "value " + v : "failed").join());                         // String
        assertEquals("value 5", CompletableFuture.completedFuture(5).handle((v, ex) -> ex == null ? "value " + v : "failed").join()); // String

        CompletableFuture<String> early = CompletableFuture.supplyAsync(() -> fetchStock("A-1"))
                .exceptionally(ex -> 0)
                .thenApply(s -> s > 0 ? "in stock" : "sold out");
        assertEquals("sold out", early.join());                      // String

        CompletableFuture<String> late = CompletableFuture.supplyAsync(() -> fetchStock("A-1"))
                .thenApply(s -> s > 0 ? "in stock" : "sold out")
                .exceptionally(ex -> "unknown");
        assertEquals("unknown", late.join());                       // String

        CompletableFuture<Integer> observed = doubled.whenComplete((v, ex) -> { });
        assertEquals(true, observed.isCompletedExceptionally()); // boolean
    }
}