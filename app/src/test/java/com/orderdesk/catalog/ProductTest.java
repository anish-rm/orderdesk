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
    @Test
    void productsWithTheSameSkuAreTheSameProduct() {
        Product full  = new Product("GUCCI-TEE-BLK-M", "Gucci cotton tee, black, M", 45000);
        Product sale  = new Product("gucci-tee-blk-m", "Gucci tee (sale)",           39900);
        Product other = new Product("ADIDAS-TEE-BLK-M", "Gucci cotton tee, black, M", 45000);

        assertEquals(true, full.equals(sale));
        assertEquals(false, full.equals(other));
        assertEquals(true, full.hashCode() == sale.hashCode());

        java.util.Set<Product> set = new java.util.HashSet<>();
        set.add(full);
        assertEquals(false, set.add(sale));
        assertEquals(1, set.size());
        for (Product p : set) {
            assertEquals(45000, p.unitPriceCents());      // which object survived?
        }
    }
}
