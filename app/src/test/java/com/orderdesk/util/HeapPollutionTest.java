package com.orderdesk.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HeapPollutionTest {
    static void legacyStore(Box raw, Object value) { raw.put(value); }

    static Box<Integer> carry(Box<Integer> b) { return b; }

    static int read(Box<Integer> b) { return b.get(); }
    @Test
    void stringSmuggledIntoBoxOfIntegerExplodesAtTheReader() {
        Box<Integer> bi = new Box<>(1);
        legacyStore(bi, "oops");
        Box<Integer> carried = carry(bi);
        Object peek = carried.get();
        assertEquals("String", peek.getClass().getSimpleName());          // runtime class of what came out
        try {
            int n = read(carried);
            fail("expected a ClassCastException");
        } catch (ClassCastException e) {
            StackTraceElement top = e.getStackTrace()[0];
            assertEquals("read", top.getMethodName());                   // the method that threw — which stage?
            assertTrue(e.getMessage().startsWith("class java.lang.String cannot be cast to class java.lang.Integer"));               // "class X cannot be cast to class Y" — fill X and Y fully qualified
        }
    }

    @Test void uncheckedConversionTrustsTheClaim() {
        Box raw = new Box("text");
        Box<Integer> claimed = raw;                                    // javac: unchecked conversion warning
        assertEquals(true, claimed.get() == raw.get());                  // same object? (no checkcast on either side)
        try {
            Integer i = claimed.get();
            fail("expected a ClassCastException");
        } catch (ClassCastException e) {
            assertEquals("uncheckedConversionTrustsTheClaim", e.getStackTrace()[0].getMethodName()); // which method is the top frame here?
        }
        assertEquals(true, ((Object) claimed.get()).getClass() == String.class);
    }
// PREDICT (commented, state javac's verdict, confirm once, re-comment):
//    error we can only put null
//   Box<?> w = bi; w.put("x");
//    error we cannot assig Box<?> to Box<T>
//   Box<Integer> fromWild = w;
}
