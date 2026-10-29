package com.orderdesk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FinallyTest {
    static StringBuilder trace = new StringBuilder();

    static int f1() {
        try { trace.append("T"); return 1; }
        finally { trace.append("F"); }
    }
    static int f2() {
        int n = 10;
        try { return n; }
        finally { n = 20; trace.append("G"); }
    }
    static int f3() {
        try { throw new IllegalStateException("lost"); }
        finally { return 3; }
    }
    static StringBuilder f4() {
        StringBuilder sb = new StringBuilder("x");
        try { return sb; }
        finally { sb.append("y"); }
    }
    static int f5() {
        try { throw new IllegalStateException("first"); }
        finally { throw new IllegalArgumentException("second"); }
    }

    @Test
    void finallySemantics() {
        trace.setLength(0);
        assertEquals(1, f1());                                   // 1
        assertEquals("TF", trace.toString());                       // 2  exact string — order of T and F
        assertEquals(10, f2());                                   // 3
        assertEquals(3, f3());                                   // 4
        assertEquals("xy", f4().toString());                        // 5  exact string
        assertEquals("second", assertThrows(IllegalArgumentException.class, () -> f5()).getMessage());   // 6  exception class AND exact message
    }
    static String classify(String s, int[] arr) {
        try {
            return "ok " + arr[Integer.parseInt(s)];
        } catch (NumberFormatException e) {
            return "nfe";
        } catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
            return "iae-or-aioobe " + e.getClass().getSimpleName();
        } catch (RuntimeException e) {
            return "rte";
        }
    }

    @Test
    void catchOrderAndMultiCatch() {
        int[] arr = {5};
        assertEquals("ok 5", classify("0", arr));              // 1  exact
        assertEquals("nfe", classify("z", arr));              // 2  exact
        assertEquals("iae-or-aioobe ArrayIndexOutOfBoundsException", classify("3", arr));              // 3  exact
        assertEquals("rte", classify("0", null));             // 4  exact  (arr[...] on a null array)
        assertEquals("nfe", classify(null, arr));             // 5  exact  (Integer.parseInt(null) — look up what it throws)
    }
}
