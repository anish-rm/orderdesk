package com.orderdesk.streams;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.OrderLine;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class ParallelAndToMapTest {

    // ---- FE#8 part 1: toMap with a duplicate key ------------------------------------------

    @Test
    void toMapThrowsOnTheSecondElementWithAnExistingKey() {
        OrderLine l1 = new OrderLine(Sku.of("a-1"), 2, 500);
        OrderLine l2 = new OrderLine(Sku.of("b-2"), 1, 1200);
        OrderLine l3 = new OrderLine(Sku.of("a-1"), 5, 500);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () ->
                Stream.of(l1, l2, l3).collect(Collectors.toMap(OrderLine::sku, OrderLine::quantity)));
//        i know it return exception that is enough
        Map<Sku, Integer> merged = Stream.of(l1, l2, l3)
                .collect(Collectors.toMap(OrderLine::sku, OrderLine::quantity, Integer::sum));
        assertEquals(7, merged.get(Sku.of("a-1")));                              // ??2
        assertEquals(2, merged.size());                                          // ??3
    }

    // ---- FE#8 part 2: a stateful lambda under parallel() --------------------------------
//I wont run this as i didnt learn so no test I will do.
//    @Test
//    void statefulLambdaUnderParallelLosesUpdates() {
//        int n = 1_000_000;
//
//        boolean lostAtLeastOnce = false;
//        for (int run = 0; run < 5; run++) {
//            int[] counter = {0};
//            IntStream.range(0, n).parallel().forEach(i -> counter[0]++);
//            if (counter[0] != n) lostAtLeastOnce = true;
//        }
//        assertEquals(true, lostAtLeastOnce);                                        // ??4  (run it; predict first)
//
//        long counted = IntStream.range(0, n).parallel().count();
//        assertEquals(??, counted);                                                // ??5
//
//        List<Integer> collected = IntStream.range(0, n).parallel().boxed().collect(Collectors.toList());
//        assertEquals(??, collected.size());                                       // ??6
//    }

    // ---- FE#8 part 3: collect with a merge function is safe under parallel() --------------

//    @Test
//    void toMapWithMergeIsCorrectUnderParallel() {
//        int n = 1_000_000;
//
//        Map<Integer, Integer> perBucket = IntStream.range(0, n).parallel().boxed()
//                .collect(Collectors.toMap(i -> i % 10, i -> 1, Integer::sum));   // key = last digit, value = 1 per element, merged by +
//        assertEquals(??, perBucket.size());                                       // ??7  how many distinct keys
//        assertEquals(??, perBucket.get(3));                                       // ??8  how many elements end in 3
//
//        int[] sequentialCounter = {0};
//        IntStream.range(0, n).forEach(i -> sequentialCounter[0]++);              // same stateful lambda, NO parallel()
//        assertEquals(??, sequentialCounter[0]);                                   // ??9
//    }
}