package com.orderdesk.lambdas;

import com.orderdesk.catalog.Product;
import com.orderdesk.catalog.Sku;
import com.orderdesk.repo.InMemoryRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FunctionalTest {

    @Test
    void methodReferences() {
        Function<String, Integer> parse = Integer::parseInt;              // static
        assertEquals(42, parse.apply("42"));

        String prefix = "ORD-";
        Function<String, String> tag = prefix::concat;                    // bound
        assertEquals("ORD-7", tag.apply("7"));

        StringBuilder sb = new StringBuilder("ab");
        Supplier<Integer> len = sb::length;                               // bound: receiver captured now
        sb.append("cd");
        assertEquals(4, len.get());
        sb = new StringBuilder("xz");

        assertEquals(4, len.get());

        Comparator<String> byText = String::compareTo;                    // unbound
        assertEquals(true, byText.compare("b", "a") > 0);

        Function<String, Sku> mk = Sku::new;                              // constructor
        assertEquals("A-1", mk.apply(" a-1 ").code());

        Supplier<List<String>> fresh = ArrayList::new;
        assertEquals(false, fresh.get() == fresh.get());

        String nothing = null;
        assertThrows(NullPointerException.class, () -> { Supplier<Integer> boom = nothing::length; });
    }

    @Test
    void comparatorsAndComposition() {
        List<Product> list = new ArrayList<>(List.of(
                new Product("B-1", "Pen", 150),
                new Product("A-1", "Pen", 120),
                new Product("C-1", "Eraser", 80)));

        list.sort(Comparator.comparing(Product::name).thenComparingLong(Product::unitPriceCents));
        assertEquals("C-1,A-1,B-1", codes(list));

        list.sort(Comparator.comparingLong(Product::unitPriceCents).reversed());
        assertEquals("B-1,A-1,C-1", codes(list));

        List<String> names = new ArrayList<>(Arrays.asList("Pen", null, "Eraser"));
        names.sort(Comparator.nullsFirst(Comparator.naturalOrder()));
        assertEquals("[null, Eraser, Pen]", names.toString());
        names.sort(Comparator.nullsLast(Comparator.reverseOrder()));
        assertEquals("[Pen, Eraser, null]", names.toString());

        Function<String, String> strip = String::strip;
        Function<String, Integer> length = String::length;
        assertEquals(2, strip.andThen(length).apply("  ab "));
        assertEquals(3, length.compose(strip).apply("  abc "));
    }

    @Test
    void optionals() {
        int[] calls = {0};
        Supplier<String> fallback = () -> { calls[0]++; return "Unknown"; };
        Optional<String> present = Optional.of("Pen");
        Optional<String> missing = Optional.ofNullable(null);

        assertEquals("Pen", present.orElse(fallback.get()));
        assertEquals(1, calls[0]);
        assertEquals("Pen", present.orElseGet(fallback));
        assertEquals(1, calls[0]);
        assertEquals("Unknown", missing.orElseGet(fallback));
        assertEquals(2, calls[0]);

        assertEquals(3, present.map(String::length).orElse(-1));
        assertEquals(-1, missing.map(String::length).orElse(-1));
        assertEquals(false, present.filter(s -> s.startsWith("E")).isPresent());
        assertEquals(true, present.map(s -> (String) null).isEmpty());

        assertEquals(true, Optional.empty() == Optional.empty());
        assertEquals(true, Optional.of("Pen").equals(present));
        assertEquals(false, Optional.of("Pen") == present);
        assertThrows(NoSuchElementException.class, () -> missing.orElseThrow());
        assertThrows(NullPointerException.class, () -> Optional.of(null));

        InMemoryRepository<Product, Sku> repo = new InMemoryRepository<>();
        repo.save(new Product("A-1", "Pen", 150));
        assertEquals("Pen", repo.findById(Sku.of("A-1")).map(Product::name).orElse("?"));
        assertEquals("?", repo.findById(Sku.of("ZZZ")).map(Product::name).orElse("?"));
    }

    private static String codes(List<Product> list) {
        StringBuilder sb = new StringBuilder();
        for (Product p : list) {
            if (sb.length() > 0) sb.append(',');
            sb.append(p.sku().code());
        }
        return sb.toString();
    }
}