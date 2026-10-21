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
}
