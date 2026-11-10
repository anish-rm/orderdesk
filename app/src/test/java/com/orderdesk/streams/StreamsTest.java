package com.orderdesk.streams;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class StreamsTest {

    // not Comparable — on purpose
    record Box(int w) {}

    // ---- M1: laziness, element-at-a-time, short-circuit ---------------------------------

    @Test
    void pipelineIsLazyAndElementAtATime() {
        List<String> log = new ArrayList<>();

        Stream<String> pipeline = Stream.of("ann", "bob", "cy", "dee", "ed")
                .filter(n -> { log.add("f:" + n); return n.length() == 3; })
                .map(n ->    { log.add("m:" + n); return n.toUpperCase(); });

        assertEquals(0, log.size());                     // ??1  entries logged so far (no terminal op yet)

        List<String> out = pipeline.limit(2).toList();

        assertEquals(List.of("ANN", "BOB"), out);                   // ??2  the collected elements, in order
        assertEquals(List.of("f:ann", "m:ann", "f:bob", "m:bob"), log);                   // ??3  EVERY log entry, in the exact order they were added
    }

    // ---- M2: sorted is a barrier; Comparable is checked late ---------------------------

    @Test
    void sortedBuffersEverythingThenEmitsUntilCancelled() {
        List<String> log = new ArrayList<>();

        Stream.of(5, 3, 8, 1)
                .peek(n -> log.add("in:" + n))
                .sorted()
                .peek(n -> log.add("out:" + n))
                .limit(2)
                .forEach(n -> { });

        assertEquals(List.of("in:5", "in:3", "in:8","in:1","out:1","out:3"), log);                   // ??4  every entry, exact order
    }

    @Test
    void sortedWithoutComparatorFailsOnlyWhenTheTerminalOperationRuns() {
        Stream<Box> s = Stream.of(new Box(2), new Box(1)).sorted();   // reaching the next line = this line did NOT throw

        assertThrows(ClassCastException.class, () -> s.toList());         // ??5  the exception class
    }

    // ---- M3: count's shortcut, toList vs Collectors.toList, single-use -----------------

    @Test
    void terminalOperationsAndSingleUse() {
        List<String> log = new ArrayList<>();

        long n = List.of("a", "b", "c").stream()
                .peek(x -> log.add(x))
                .map(String::toUpperCase)
                .count();

        assertEquals(3, n);                              // ??6
        assertEquals(0, log.size());                     // ??7  how many times peek's consumer ran

        List<String> a = Stream.of("x", "y").collect(Collectors.toList());
        List<String> b = Stream.of("x", "y").toList();

        assertEquals("ArrayList", a.getClass().getSimpleName()); // ??8  simple class name (no package, no outer class)
        assertEquals("ListN", b.getClass().getSimpleName()); // ??9
        assertThrows(UnsupportedOperationException.class, () -> b.add("z"));         // ??10

        Stream<String> once  = Stream.of("p", "q");
        Stream<String> upper = once.map(String::toUpperCase);

        assertThrows(IllegalStateException.class, () -> once.map(String::toLowerCase));   // ??11
        assertEquals(List.of("P","Q"), upper.toList());                      // ??12  does the first branch still work?
    }

    // ---- Project: an Order's lines through a pipeline ----------------------------------

    @Test
    void orderLinesThroughAPipeline() {
        Order order = new Order("o-1", List.of(
                new OrderLine(Sku.of("A-1"), 1, 500),
                new OrderLine(Sku.of("B-2"), 3, 200),
                new OrderLine(Sku.of("C-3"), 2, 900),
                new OrderLine(Sku.of("D-4"), 5, 100)));

        List<Sku> skus = order.lines().stream()
                .filter(l -> l.quantity() >= 2)
                .sorted(Comparator.comparingLong((OrderLine l) -> l.lineTotalCents()).reversed())
                .map(OrderLine::sku)
                .toList();

        assertEquals(List.of(Sku.of("C-3"), Sku.of("B-2"), Sku.of("D-4")), skus);   // ??13  three codes, in order

        Optional<OrderLine> firstBig = order.lines().stream()
                .filter(l -> l.lineTotalCents() > 1000)
                .findFirst();

        assertEquals(Sku.of("C-3"), firstBig.orElseThrow().sku());   // ??14

        Optional<OrderLine> none = order.lines().stream()
                .filter(l -> l.quantity() > 10)
                .findFirst();

        assertEquals(false, none.isPresent());                           // ??15
    }
}