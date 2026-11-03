package com.orderdesk.catalog;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BridgeTest {
    @Test
    void javacGeneratesABridgeForId() throws Exception {
        int idMethods = 0;
        int bridges = 0;
        String bridgeReturnType = null;
        for (java.lang.reflect.Method m : Product.class.getDeclaredMethods()) {
            if (!m.getName().equals("id")) continue;
            idMethods++;
            if (m.isBridge()) { bridges++; bridgeReturnType = m.getReturnType().getName(); }
        }
        assertEquals(2,   idMethods);                                              // how many id() methods the class file holds
        assertEquals(1,   bridges);                                                // how many are bridges
        assertEquals("java.lang.Object", bridgeReturnType);                                       // bridge's return type, fully qualified
        assertEquals("Sku", Product.class.getMethod("id").getReturnType().getSimpleName());   // which one getMethod picks
    }
}
