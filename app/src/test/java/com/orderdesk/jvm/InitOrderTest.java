package com.orderdesk.jvm;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InitOrderTest {

    // ---- test 1: which uses initialize a class ----------------------------------

    static int probeInits = 0;                       // lives in InitOrderTest, so reading it never touches Probe

    static class Probe {
        static { probeInits++; }
        static final int MAX = 10;                   // compile-time constant
        static int value = 1;
    }

    @Test
    void onlyActiveUsesInitialize() throws Exception {
        assertEquals(0, probeInits);                // before anything

        Class<?> literal = Probe.class;
        assertEquals(0, probeInits);                // after the class literal

        Probe[] arr = new Probe[3];
        assertEquals(0, probeInits);                // after creating an array of Probe

        int max = Probe.MAX;
        assertEquals(0, probeInits);                // after reading the constant

        Class<?> loaded = InitOrderTest.class.getClassLoader().loadClass("com.orderdesk.jvm.InitOrderTest$Probe");
        assertEquals(0, probeInits);                // after loadClass

        int v = Probe.value;
        assertEquals(1, probeInits);                // after reading a non-constant static

        Class<?> named = Class.forName("com.orderdesk.jvm.InitOrderTest$Probe");
        assertEquals(1, probeInits);                // after 1-arg forName, class already initialized

        assertSame(literal, named);
        assertEquals(10 + 1 + 3, max + v + arr.length);
    }

    // ---- test 2: textual order inside <clinit> ----------------------------------

    static class Puzzle {
        static Puzzle instance = new Puzzle();
        static int counter = 5;
        Puzzle() { counter++; }
    }

    static class Swapped {
        static int counter = 5;
        static Swapped instance = new Swapped();
        Swapped() { counter++; }
    }

    @Test
    void staticInitializersRunInTextualOrder() {
        assertEquals(5, Puzzle.counter);
        assertEquals(6, Swapped.counter);
    }

    // ---- test 3: a failing <clinit> poisons the class -----------------------------

    static class Broken {
        static int port = Integer.parseInt("eighty");
    }

    @Test
    void failedInitializerIsPermanent() {
        Throwable first = assertThrows(ExceptionInInitializerError.class, () -> System.out.println(Broken.port));
        assertEquals(NumberFormatException.class, first.getCause().getClass());

        Throwable second = assertThrows(NoClassDefFoundError.class, () -> System.out.println(Broken.port));
    }
}