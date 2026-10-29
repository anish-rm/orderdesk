package com.orderdesk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ExceptionTreeTest {
    @Test
    void theThrowableTree() {
        Throwable t = new IllegalArgumentException("bad sku");
        assertEquals("java.lang.IllegalArgumentException: bad sku", t.toString());                                           // 1  exact string
        assertEquals(null, new IllegalStateException().getMessage());               // 2
        assertEquals("java.lang.IllegalStateException", new IllegalStateException().toString());                 // 3  exact string
        assertEquals("Exception", RuntimeException.class.getSuperclass().getSimpleName()); // 4  a String
        assertEquals("Throwable", Error.class.getSuperclass().getSimpleName());            // 5  a String
        assertEquals(true, new ArithmeticException() instanceof RuntimeException);  // 6
        Throwable io = new java.io.IOException();
        Throwable soe = new StackOverflowError();
        assertEquals(false, io instanceof RuntimeException);     // 7
        assertEquals(false, soe instanceof Exception);           // 8
    }

    static int depth = 0;
    static void c() { depth = 3; throw new IllegalStateException("from c"); }
    static void b() { depth = 2; c(); depth = 20; }
    static int a() {
        depth = 1;
        try { b(); return 100; }
        catch (IllegalStateException e) { return depth; }
    }

    @Test
    void unwindingPopsFramesUntilAHandlerMatches() {
        assertEquals(3, a());                                                       // 1  depth seen by the handler
        assertEquals("from c", assertThrows(IllegalStateException.class, () -> c()).getMessage());   // 2  exact string
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> b());
        assertEquals("c", e.getStackTrace()[0].getMethodName());                      // 3  exact string — frame where the object was constructed
        assertEquals("b", e.getStackTrace()[1].getMethodName());                      // 4  exact string
    }
}
