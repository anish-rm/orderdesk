package com.orderdesk;

import com.orderdesk.catalog.Product;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StackTraceTest {

    @Test void npeIsThrownInTheCallerNotInProduct() {
        NullPointerException e = assertThrows(NullPointerException.class, () -> Demo.len(null));
        StackTraceElement top = e.getStackTrace()[0];
        assertEquals("com.orderdesk.Demo", top.getClassName());            // fully qualified
        assertEquals("name", top.getMethodName());
        assertEquals(4,   top.getLineNumber());
        assertTrue(e.getMessage().contains("because \"p\" is null"));
    }

    @Test void overflowIsAnErrorAndTheTraceIsCapped() {
        StackOverflowError e = assertThrows(StackOverflowError.class, () -> new Recursion().dive(0));
        assertEquals(1024, e.getStackTrace().length);
        assertEquals("dive", e.getStackTrace()[0].getMethodName());
    }

    @Test void constructorFramesAreNamedInit() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Product("AB-12", "Widget", 0));
        assertEquals("<init>", e.getStackTrace()[0].getMethodName());
        assertEquals(13,   e.getStackTrace()[0].getLineNumber());
        assertEquals("<init>", e.getStackTrace()[1].getMethodName());
        assertEquals(19,   e.getStackTrace()[1].getLineNumber());
//        i predicted constructorFramesAreNamedInit but got this lmbda in name
        assertEquals("lambda$constructorFramesAreNamedInit$0", e.getStackTrace()[2].getMethodName());      // the frame that CALLED the convenience constructor — think about where that is
    }
}
