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

    @Test
    void discountIsAClosedHierarchy() {
        assertEquals(true, Discount.class.isSealed());                                            // 1
        assertEquals(4, Discount.class.getPermittedSubclasses().length);                       // 2
        assertEquals(false, Combo.class.isSealed());                                               // 3
        assertEquals(true, java.lang.reflect.Modifier.isFinal(NoDiscount.class.getModifiers()));  // 4
        assertEquals(false, Stackable.class.isSealed());                                           // 5
    }

    static String label(Discount d) {              // put this in DiscountTest as a static helper
        return switch (d) {
            case PercentOff p when p.apply(100) <= 50 -> "deep";
            case PercentOff p -> "percent";
            case AmountOff a  -> "amount";
            case NoDiscount n -> "none";
            case Combo c      -> "combo " + c.parts();
        };
    }

    @Test
    void patternSwitchDispatchesOnRuntimeClass() {
        Discount a = new PercentOff(10);
        Discount b = new PercentOff(50);
        Discount c = new Combo(a, new AmountOff(5));
        Object   o = Discount.none();
        assertEquals("percent", label(a));                                                      // 1  exact string
        assertEquals("deep", label(b));                                                      // 2  exact string
        assertEquals("combo 2", label(c));                                                      // 3  exact string
        assertEquals("none", label((Discount) o));                                           // 4  exact string
        assertThrows(NullPointerException.class, () -> label(null));                                             // 5  exception class
    }
}