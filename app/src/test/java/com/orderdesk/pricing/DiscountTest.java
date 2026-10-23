package com.orderdesk.pricing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DiscountTest {

    @Test
    void baseDiscountChangesNothing() {
        Discount d = Discount.none();
        assertEquals(1000, d.apply(1000));
        assertEquals("Discount[none]", d.describe());
    }

    @Test
    void percentOffThroughBaseReference() {
        Discount d = new PercentOff(10);                
        assertEquals(900, d.apply(1000));
        assertEquals(900, d.apply(999));
        assertEquals("Discount[10% off]", d.describe());
    }

    @Test
    void amountOffFloorsAtZero() {
        Discount d = new AmountOff(300);
        assertEquals(700, d.apply(1000));
        assertEquals(0, d.apply(250));
    }

    @Test
    void guardsRejectBadInput() {
        assertThrows(IllegalArgumentException.class, () -> new PercentOff(0));
        assertThrows(IllegalArgumentException.class, () -> new PercentOff(101));
        assertThrows(IllegalArgumentException.class, () -> new AmountOff(0));
    }

    @Test
    void noneIsAFactoryNotAConstructor() {
        Discount d = Discount.none();
        assertEquals(1000, d.apply(1000));
        assertEquals("Discount[none]", d.describe());
        assertEquals("NoDiscount", d.getClass().getSimpleName());   // the JVM
    }
}