package com.orderdesk.order;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NestedClassesTest {
    static class Outer {
        int x = 1;
        static class S { }
        class I { int read() { return x; } }
    }

    @Test
    void onlyInnerClassesCarryTheOuterPointer() {
        Outer o = new Outer();
        Outer.I i = o.new I();
        assertEquals(0, Outer.S.class.getDeclaredFields().length);                       // 1
        assertEquals(1, Outer.I.class.getDeclaredFields().length);                       // 2
        assertEquals("this$0", Outer.I.class.getDeclaredFields()[0].getName());                 // 3  exact string (D16 M4 Step 3)
        assertEquals(1, Outer.I.class.getDeclaredConstructors()[0].getParameterCount()); // 4
        assertEquals(true, Outer.S.class.getName().endsWith("$S"));                         // 5
        assertEquals(1, i.read());                                                       // 6
    }
}
