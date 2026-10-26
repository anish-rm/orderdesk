package com.orderdesk.catalog;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SkuTest {
    @Test
    void normalizesToUpperCaseAndStrips() {
        assertEquals("AB-12", Sku.of("  ab-12 ").code());
    }
    @Test void rejectsBlank(){
        assertThrows(IllegalArgumentException.class, () -> Sku.of("   "));
    }
    @Test void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> Sku.of(null));
    }
    @Test void rejectsInnerSpaces(){
        assertThrows(IllegalArgumentException.class, () -> Sku.of("AB 12"));
    }
    @Test void innerTab() {
        assertEquals("AB\t12", Sku.of("AB\t12").code());
    }
    @Test
    void equalsComparesCode() {
        Sku a = Sku.of("AB-12");
        Sku b = Sku.of("AB-12");
        Sku c = a;

        assertEquals(false, a == b);
        assertEquals(true, a.equals(b));
        assertEquals(true, a.equals(c));
        assertEquals(true, a.code().equals(b.code()));
        assertEquals(true, a.hashCode() == a.hashCode());
    }

    @Test
    void equalsFollowsTheContract() {
        Sku a = Sku.of("AB-12");
        Sku b = Sku.of("ab-12");          // of() normalises, so the codes match
        Object asObject = b;

        assertEquals(true, a.equals(b));
        assertEquals(true, b.equals(a));
        assertEquals(true, a.equals(asObject));
        assertEquals(false, a.equals(null));
        assertEquals(false, a.equals("AB-12"));
        assertEquals(false, a == b);
    }

    @Test
    void equalSkusShareHashCodeAndCollapseInAHashSet() {
        Sku a = Sku.of("AB-12");
        Sku b = Sku.of("ab-12");

        assertEquals(true, a.hashCode() == b.hashCode());
        assertEquals(true, a.hashCode() == "AB-12".hashCode());

        java.util.Set<Sku> set = new java.util.HashSet<>();
        set.add(a);
        assertEquals(true, set.contains(b));
        assertEquals(false, set.add(b));
        assertEquals(1, set.size());
    }

    @Test
    void toStringIsReadable() {
        assertEquals("Sku[code=AB-12]", Sku.of(" ab-12 ").toString());
        assertEquals("Sku[code=X1]", "" + Sku.of("x1"));
    }

    @Test
    void recordGeneratesTheObjectMethods() {
        Sku a = new Sku(" ab-12 ");
        Sku b = Sku.of("AB-12");                  // keep of() as a thin alias for now — Lab A decides its fate

        assertEquals("Sku[code=AB-12]", a.toString());                                 // 1  exact string
        assertEquals(true, a.equals(b));                                    // 2
        assertEquals(false, a == b);                                         // 3
        assertEquals(true, a.hashCode() == b.hashCode());                   // 4
        assertEquals("X1", new Sku("x1").code());                           // 5
        assertEquals("Record", Sku.class.getSuperclass().getSimpleName());      // 6  a String
        assertThrows(IllegalArgumentException.class, () -> new Sku("a b"));                           // 7
    }
}
