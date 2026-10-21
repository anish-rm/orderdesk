package com.orderdesk.catalog;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductTest {
    @Test
    void buildsAValidProduct(){
        Product p = new Product(Sku.of("AB-12"), "Widget", 1999);
        assertEquals("AB-12",p.sku().code());
        assertEquals("Widget",p.name());
        assertEquals(1999, p.unitPriceCents());
    }
    @Test void convenienceConstructorFunnelsToTheValidatingOne() {
        Product p = new Product("ab-12", "Widget", 1999);
        assertEquals("AB-12", p.sku().code());
    }
    @Test void rejectsZeroPrice()   {
        assertThrows(IllegalArgumentException.class, () -> new Product("AB-12", "Widget", 0));
    }
    @Test void rejectsBlankName()   {
        assertThrows(IllegalArgumentException.class, () -> new Product("AB-12", " ", 1999));
    }
}
