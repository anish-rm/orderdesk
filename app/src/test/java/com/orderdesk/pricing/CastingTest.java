package com.orderdesk.pricing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CastingTest {
    @Test
    void castsAreCheckedOnTheObjectAtRunTime() {
        Discount d = new PercentOff(10);
        Object o = d;

        assertSame(d, (Discount) o);                       // downcast Object → Discount: passes, same reference
        assertEquals(true, o instanceof PercentOff);
        assertEquals(false, o instanceof AmountOff);

        Discount none = Discount.none();
        assertThrows(ClassCastException.class, () -> { PercentOff p = (PercentOff) none; });

        Discount nul = null;
        assertEquals(false, nul instanceof Discount);
        PercentOff fromNull = (PercentOff) nul;
        assertNull(fromNull);

    }

    @Test
    void everyClassIsAnObject() {
        Discount d = new PercentOff(10);
        assertEquals("com.orderdesk.pricing.PercentOff", d.getClass().getName());
        assertEquals("java.lang.Object", d.getClass().getSuperclass().getName());
        assertEquals(null, Object.class.getSuperclass());
        assertTrue(d.toString().startsWith("com.orderdesk.pricing.PercentOff@"));          // the part before the @
    }
}