package com.orderdesk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ResourceTest {
    static final StringBuilder log = new StringBuilder();
    static int opened = 0;
    static int closed = 0;
    static class Probe implements AutoCloseable {
        final String name;
        Probe(String name) { this.name = name; opened++; log.append("open ").append(name).append(';'); }
        @Override public void close() { closed++; log.append("close ").append(name).append(';'); }
    }
    static class BadProbe implements AutoCloseable {
        final String name;
        BadProbe(String name) { this.name = name; }
        @Override public void close() { throw new IllegalStateException("close " + name + " failed"); }
    }
    static class StockFileCorruptException extends Exception {
        StockFileCorruptException(String message) { super(message); }
    }
    static class StockLevel {
        private int stock = 0;
        private final boolean corrupt;
        StockLevel(boolean corrupt) { this.corrupt = corrupt; }
        int readFromFile() throws StockFileCorruptException {
            if (corrupt) throw new StockFileCorruptException("bad line 3");
            return 40;
        }
        void loadSwallowing()   { try { stock = readFromFile(); } catch (StockFileCorruptException e) { } }
        void loadTranslating()  { try { stock = readFromFile(); } catch (StockFileCorruptException e) { throw new IllegalStateException("stock unavailable", e); } }
        boolean canFulfil(int qty) { return stock >= qty; }
    }
    static void processWithoutTwr(int failAt) {
        for (int i = 1; i <= 3; i++) {
            Probe p = new Probe("p" + i);
            if (i == failAt) throw new IllegalStateException("fail at " + i);
            p.close();
        }
    }
    static void processWithTwr(int failAt) {
        for (int i = 1; i <= 3; i++) {
            try (Probe p = new Probe("p" + i)) {
                if (i == failAt) throw new IllegalStateException("fail at " + i);
            }
        }
    }

    @Test
    void twrClosesInReverseOrderBeforeCatch(){
        try (Probe a = new Probe("a"); Probe b = new Probe("b")) {
            log.append("body;");
            throw new IllegalStateException("boom");
        } catch (IllegalStateException e) {
            log.append("catch;");
        }
        assertEquals("open p1;close p1;open p2;open p1;close p1;open p2;close p2;open a;open b;body;close b;close a;catch;", log.toString());
    }

    @Test
    void twrKeepsBodyExceptionAsPrimary() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> {
            try (BadProbe a = new BadProbe("a"); BadProbe b = new BadProbe("b")) {
                throw new IllegalStateException("boom");
            }
        });
        assertEquals("boom", e.getMessage());                               // 2
        assertEquals(2, e.getSuppressed().length);                       // 3
        assertEquals("close b failed", e.getSuppressed()[0].getMessage());            // 4  exact
        assertEquals(null, e.getCause());                                   // 5
    }

    @Test
    void finallyLosesBodyException() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> {
            BadProbe a = new BadProbe("a");
            try {
                throw new IllegalStateException("boom");
            } finally {
                a.close();
            }
        });
        assertEquals("close a failed", e.getMessage());                               // 6  exact
        assertEquals(0, e.getSuppressed().length);                       // 7
    }

    @Test
    void leakWithoutTryWithResources() {
        opened = 0; closed = 0;
        assertThrows(IllegalStateException.class, () -> processWithoutTwr(2));
        assertEquals(2, opened);                                         // 8
        assertEquals(1, closed);                                         // 9   opened − closed = the leak
        opened = 0; closed = 0;
        assertThrows(IllegalStateException.class, () -> processWithTwr(2));
        assertEquals(2, opened);                                         // 10
        assertEquals(2, closed);                                         // 11
    }

    @Test
    void swallowedCheckedExceptionGivesPlausibleWrongAnswer() {
        StockLevel good = new StockLevel(false);
        good.loadSwallowing();
        assertEquals(true, good.canFulfil(5));                              // 12
        StockLevel bad = new StockLevel(true);
        bad.loadSwallowing();
        assertEquals(false, bad.canFulfil(5));                               // 13  no exception anywhere — that's the bug
        StockLevel bad2 = new StockLevel(true);
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> bad2.loadTranslating());
        assertEquals("StockFileCorruptException", e.getCause().getClass().getSimpleName());      // 14
        assertEquals("bad line 3", e.getCause().getMessage());                    // 15  exact
    }
}
