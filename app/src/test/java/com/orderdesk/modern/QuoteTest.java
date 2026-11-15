package com.orderdesk.modern;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class QuoteTest {

    @Test
    void sameAsLegacy() {
        List<String> skus = new ArrayList<>(List.of("A-1", "B-2"));
        LegacyQuote old = new LegacyQuote("Acme", skus, "PRO");
        Quote modern = new Quote("Acme", skus, Tier.PRO);

        assertEquals(10, modern.discountPercent());                       // int
        assertEquals(old.describe(7), modern.describe(7));
        assertEquals(old.describe("rush"), modern.describe("rush"));
        assertEquals(old.describe(3.5), modern.describe(3.5));
        assertEquals("Quote for Acme\ntier PRO\nqty 7\n", modern.describe(7));                           // exact string, write \n explicitly
    }

    @Test
    void recordSemantics() {
        List<String> skus = new ArrayList<>(List.of("A-1"));
        Quote a = new Quote("Acme", skus, Tier.BASIC);
        Quote b = new Quote("Acme", List.of("A-1"), Tier.BASIC);

        assertEquals(true, a.equals(b));                                    // boolean
        assertEquals(false, a == b);                                         // boolean
        assertEquals("Quote[customer=Acme, skus=[A-1], tier=BASIC]", a.toString());                                 // exact record toString (D15 format)

        skus.add("Z-9");                                                  // mutate the list we passed in
        assertEquals(1, a.skus().size());                                // int
        assertThrows(UnsupportedOperationException.class, () -> a.skus().add("Q-1"));                // exception class
    }
}