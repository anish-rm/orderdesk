package com.orderdesk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ChainingTest {
    static void inner() { throw new IllegalArgumentException("root"); }
    static void outer() {
        try { inner(); }
        catch (IllegalArgumentException e) { throw new IllegalStateException("wrapped", e); }
    }
    static void lossy() {
        try { inner(); }
        catch (IllegalArgumentException e) { throw new IllegalStateException("wrapped: " + e.getMessage()); }
    }

    @Test
    void causesSurviveWrapping() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> outer());
        assertEquals("wrapped", e.getMessage());                                  // 1  exact
        assertEquals("IllegalArgumentException", e.getCause().getClass().getSimpleName());         // 2  exact
        assertEquals("root", e.getCause().getMessage());                       // 3  exact
        assertEquals("inner", e.getCause().getStackTrace()[0].getMethodName()); // 4  exact — where the ROOT was constructed
        assertEquals("outer", e.getStackTrace()[0].getMethodName());            // 5  exact — where the WRAPPER was constructed

        IllegalStateException l = assertThrows(IllegalStateException.class, () -> lossy());
        assertEquals("wrapped: root", l.getMessage());                                  // 6  exact
        assertEquals(null, l.getCause());                                    // 7

        IllegalStateException once = new IllegalStateException("x", null);
        assertThrows(IllegalStateException.class, () -> once.initCause(new RuntimeException()));    // 8  exception class — read Step 4

        IllegalStateException p = new IllegalStateException("primary");
        p.addSuppressed(new IllegalArgumentException("cleanup"));
        assertEquals(1, p.getSuppressed().length);                        // 9
        assertEquals(null, p.getCause());                                    // 10
    }
}
