package com.orderdesk.pricing;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ComboTest {

    @Test
    void appliesFirstThenSecond() {
        Discount a = new Combo(new PercentOff(10), new AmountOff(300));
        Discount b = new Combo(new AmountOff(300), new PercentOff(10));
        assertEquals(600, a.apply(1000));
        assertEquals(630, b.apply(1000));    // order matters — trace both exactly
        assertEquals(600, a.apply(999));
        assertEquals(630, b.apply(999));     // integer division happens inside PercentOff — where in the chain?
    }

    @Test
    void resolvesTheDiamondExplicitly() {
        Combo c = new Combo(new PercentOff(10), new AmountOff(300));
        assertEquals("Discount[10% off then 300 cents off] 2-part stack", c.describe());

        Discount asDiscount = c;
        Stackable asStackable = c;
        assertEquals("Discount[10% off then 300 cents off] 2-part stack", asDiscount.describe());
        assertEquals("Discount[10% off then 300 cents off] 2-part stack", asStackable.describe());   //no body wont change
    }
    @Test
    void rejectsNullParts() {
        assertThrows(IllegalArgumentException.class, () -> new Combo(null, new AmountOff(1)));
        assertThrows(IllegalArgumentException.class, () -> new Combo(new AmountOff(1), null));
    }
}
