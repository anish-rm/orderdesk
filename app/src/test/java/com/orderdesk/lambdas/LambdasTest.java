package com.orderdesk.lambdas;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LambdasTest {

    @FunctionalInterface
    interface Pricer {
        long price(long cents);
    }

    private int retries = 3;

    // ---- M1 + M2: target type and the six shapes ------------------------------------------

    @Test
    void shapesAndTargetTypes() {
        Pricer tenOff = cents -> cents - 1000;
        Function<String, Integer> len = s -> s.length();
        Supplier<String> prefix = () -> "ORD-";
        Predicate<Integer> even = n -> n % 2 == 0;
        BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);
        UnaryOperator<String> upper = s -> s.strip().toUpperCase();

        assertEquals(1500, tenOff.price(2500));
        assertEquals(9, len.apply("OrderDesk"));
        assertEquals("ORD-3", prefix.get() + len.apply("Sku"));
        assertEquals(true, even.test(10));
        assertEquals(false, even.negate().test(10));
        assertEquals(false, even.and(n -> n > 100).test(10));
        assertEquals("ababab", repeat.apply("ab", 3));
        assertEquals("PAID", upper.apply("  paid "));

        List<String> seen = new ArrayList<>();
        Consumer<String> remember = s -> seen.add(s);     // boolean result of add() is discarded
        remember.accept("A");
        remember.accept("A");
        assertEquals(2, seen.size());

        Map<String, Integer> stock = new HashMap<>();
        BiFunction<Integer, Integer, Integer> sum = (oldQty, newQty) -> oldQty + newQty;
        stock.merge("SKU-1", 5, sum);
        stock.merge("SKU-1", 3, sum);
        stock.merge("SKU-2", 4, sum);
        assertEquals(8, stock.get("SKU-1"));
        assertEquals(4, stock.get("SKU-2"));
    }

    // ---- M3: capture and `this` ------------------------------------------------------------

    @Test
    void captureAndThis() {
        int snapshot = retries;
        Supplier<Integer> s = () -> snapshot + retries;
        retries = 5;
        assertEquals(8, s.get());

        StringBuilder out = new StringBuilder();
        List<Runnable> jobs = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            int copy = i;
            jobs.add(() -> out.append(copy));
        }
        for (String tag : List.of("a", "b")) {
            jobs.add(() -> out.append(tag));
        }
        for (Runnable job : jobs) {
            job.run();
        }
        assertEquals("012ab", out.toString());

        out.setLength(0);
        Runnable viaLambda = () -> out.append(this.getClass().getName());
        Runnable viaAnon = new Runnable() {
            @Override
            public void run() {
                out.append(this.getClass().getName());
            }
        };
        viaLambda.run();
        out.append('|');
        viaAnon.run();
        assertEquals("com.orderdesk.lambdas.LambdasTest|com.orderdesk.lambdas.LambdasTest$1", out.toString());
    }

    // ---- M3: what the JVM builds -----------------------------------------------------------

    @Test
    void lambdaObjectsAndHiddenClasses() {
        Pricer a = identity();
        Pricer b = identity();
        assertEquals(true, a == b);
        assertEquals(false, minus(1) == minus(1));
        assertEquals(false, anon() == anon());

        assertEquals(true, a.getClass().isHidden());
        assertEquals(false, anon().getClass().isHidden());

        assertTrue(a.getClass().getName().startsWith("com.orderdesk.lambdas.LambdasTest$$Lambda"));
        assertEquals("com.orderdesk.lambdas.LambdasTest$2", anon().getClass().getName());
    }

    private static Pricer identity() {
        return cents -> cents;
    }

    private static Pricer minus(long off) {
        return cents -> cents - off;
    }

    private static Pricer anon() {
        return new Pricer() {
            @Override
            public long price(long cents) {
                return cents;
            }
        };
    }
}