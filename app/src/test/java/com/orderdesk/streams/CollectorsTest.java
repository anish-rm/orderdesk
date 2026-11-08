package com.orderdesk.streams;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.OrderLine;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CollectorsTest {

    private final OrderLine l1 = new OrderLine(Sku.of("a-1"), 2, 500);    // lineTotalCents = 1000
    private final OrderLine l2 = new OrderLine(Sku.of("b-2"), 1, 1200);   // lineTotalCents = 1200
    private final OrderLine l3 = new OrderLine(Sku.of("a-1"), 5, 500);    // lineTotalCents = 2500

    // ---- M1 + M2: toMap promises unique keys; groupingBy keeps duplicates ----------------

    @Test
    void toMapPromisesUniqueKeysAndGroupingByKeepsDuplicates() {
        Map<Sku, Integer> unique = Stream.of(l1, l2)
                .collect(Collectors.toMap(OrderLine::sku, OrderLine::quantity));
        assertEquals(2, unique.size());                                           // ??1
        assertEquals("HashMap", unique.getClass().getSimpleName());                       // ??2  the map class, as a String

        assertThrows(IllegalStateException.class, () -> Stream.of(l1, l3)
                .collect(Collectors.toMap(OrderLine::sku, OrderLine::quantity)));  // ??3  the exception class

        Map<Sku, Integer> merged = Stream.of(l1, l2, l3)
                .collect(Collectors.toMap(OrderLine::sku, OrderLine::quantity, Integer::sum));
        assertEquals(7, merged.get(Sku.of("a-1")));                               // ??4

        Map<Sku, Integer> keepFirst = Stream.of(l1, l2, l3)
                .collect(Collectors.toMap(OrderLine::sku, OrderLine::quantity, (old, incoming) -> old));
        assertEquals(2, keepFirst.get(Sku.of("a-1")));                            // ??5

        Map<Sku, Long> linesPerSku = Stream.of(l1, l2, l3)
                .collect(Collectors.groupingBy(OrderLine::sku, Collectors.counting()));
        assertEquals(2, linesPerSku.get(Sku.of("a-1")));                          // ??6

        Map<Sku, Long> centsPerSku = Stream.of(l1, l2, l3)
                .collect(Collectors.groupingBy(OrderLine::sku, Collectors.summingLong(OrderLine::lineTotalCents)));
        assertEquals(3500, centsPerSku.get(Sku.of("a-1")));                          // ??7

        Map<Boolean, List<OrderLine>> partitioned = Stream.of(l1, l2)
                .collect(Collectors.partitioningBy(line -> line.lineTotalCents() >= 2000));
        assertEquals(List.of(), partitioned.get(true));                                   // ??8  what the true side holds when no element qualified

        Map<Boolean, List<OrderLine>> grouped = Stream.of(l1, l2)
                .collect(Collectors.groupingBy(line -> line.lineTotalCents() >= 2000));
        assertEquals(null, grouped.get(true));                                       // ??9  what groupingBy gives for a key it never saw
    }

    // ---- M2: finishers turn scratch containers into results ---------------------------

    @Test
    void finishersTurnScratchContainersIntoResults() {
        Object n = Stream.of(l1, l2, l3).collect(Collectors.counting());
        assertEquals("Long", n.getClass().getSimpleName());                            // ??10 the RESULT class, not the container

        String codes = Stream.of(l1, l2, l3)
                .map(line -> line.sku().code())
                .collect(Collectors.joining(", ", "[", "]"));
        assertEquals("[A-1, B-2, A-1]", codes);                                                   // ??11 exact String

        String none = Stream.<String>empty().collect(Collectors.joining(", ", "[", "]"));
        assertEquals("[]", none);                                                    // ??12 exact String

        Double avgQtyA1 = Stream.of(l1, l3).collect(Collectors.averagingInt(OrderLine::quantity));
        assertEquals(3.5, avgQtyA1);                                                // ??13

        Double avgEmpty = Stream.<OrderLine>empty().collect(Collectors.averagingInt(OrderLine::quantity));
        assertEquals(0.0, avgEmpty);                                                // ??14

        Map<Sku, Set<Long>> pricesPerSku = Stream.of(l1, l2, l3)
                .collect(Collectors.groupingBy(OrderLine::sku,
                        Collectors.mapping(OrderLine::unitPriceCents, Collectors.toSet())));
        assertEquals(1, pricesPerSku.get(Sku.of("a-1")).size());                  // ??15

        Map<Sku, List<Integer>> qtysPerSku = Stream.of(l1, l2, l3)
                .collect(Collectors.groupingBy(OrderLine::sku,
                        Collectors.mapping(OrderLine::quantity, Collectors.toList())));
        assertEquals(List.of(2,5), qtysPerSku.get(Sku.of("a-1")));                           // ??16 the list, written as List.of(...)

        TreeMap<Sku, Long> sortedTotals = Stream.of(l3, l2, l1)
                .collect(Collectors.groupingBy(OrderLine::sku, TreeMap::new,
                        Collectors.summingLong(OrderLine::lineTotalCents)));
        assertEquals(Sku.of("a-1"), sortedTotals.firstKey());                                 // ??17 written as Sku.of("...")
    }

    // ---- M3: reduce folds into one value ------------------------------------------------

    @Test
    void reduceFoldsIntoOneValue() {
        List<String> log = new ArrayList<>();

        assertEquals(8, Stream.of(2, 1, 5).reduce(0, Integer::sum));              // ??18
        assertEquals(9, Stream.of(2, 1, 5).reduce(1, Integer::sum));              // ??19
        assertEquals(false, Stream.<Integer>empty().reduce(Integer::sum).isPresent()); // ??20
        assertEquals(0, Stream.<Integer>empty().reduce(0, Integer::sum));         // ??21

        Long total = Stream.of(l1, l2, l3).reduce(0L,
                (Long running, OrderLine line) -> running + line.lineTotalCents(),
                (Long x, Long y) -> { log.add("combine"); return x + y; });
        assertEquals(4700, total);                                                   // ??22
        assertEquals(0, log.size());                                              // ??23 how many times the combiner ran

        String csv = Stream.of("A-1", "B-2", "C-3").reduce("", (acc, s) -> acc + "," + s);
        assertEquals(",A-1,B-2,C-3", csv);                                                     // ??24 exact String, defect included

        Optional<OrderLine> priciest = Stream.of(l1, l2, l3)
                .max(Comparator.comparingLong(OrderLine::lineTotalCents));
        assertEquals(5, priciest.get().quantity());                               // ??25
    }
}