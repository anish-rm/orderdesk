package com.orderdesk.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


final class Box<T> {
    private T value;
    public Box(T value)      { this.value = value; }
    public T get()           { return value; }
    public void put(T value) { this.value = value; }
    static double total(Box<? extends Number> b) { return b.get().doubleValue(); }

    static void fill(Box<? super Integer> b) { b.put(42); }

    static <T> void copy(Box<? extends T> from, Box<? super T> to) { to.put(from.get()); }
}

class WildcardTest {
    @Test
    void extendsReadsAsNumber() {
        Box<Integer> bi = new Box<>(5);
        assertEquals(5.0, Box.total(bi));
        Box<? extends Number> view = bi;
        Number n = view.get();
//         give compile error cabn only put null
//        view.put(9);
        assertEquals("Integer", n.getClass().getSimpleName());
    }

    @Test void superWritesInteger() {
        Box<Object> bo = new Box<>("text");
        Box.fill(bo);
        assertEquals(42, bo.get());
        assertEquals("java.lang.Integer", bo.get().getClass().getName());
//        can only pass Integer and its supertype to fill, so below is compile error
//        Box<Double> bd = new Box<>(1.0);
//        Box.fill(bd);
    }

    @Test void copyAcrossTypes() {
        Box<Integer> src = new Box<>(7);
        Box<Number>  dst = new Box<>(0.5);
        Box.copy(src, dst);
        assertEquals(7, dst.get());                                  // ?? the value — same warning
        assertEquals("Integer", dst.get().getClass().getSimpleName());     // ?? runtime class name
    }
}
