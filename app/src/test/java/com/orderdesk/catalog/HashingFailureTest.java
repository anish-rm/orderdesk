package com.orderdesk.catalog;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class HashingFailureTest {
    @Test
    void tenThousandEqualSkusCollapseToOne() {
        Set<Sku> set = new HashSet<>();
        for (int i = 0; i < 10_000; i++) {
            set.add(Sku.of("AB-12"));          // 10,000 distinct objects, all equal
        }
        assertEquals(1, set.size());
        assertEquals(true, set.contains(Sku.of("ab-12")));
    }

    @Test
    void mutatingAKeyAfterInsertMakesTheEntryUnreachable() {
        java.util.Map<MutableCode, String> byCode = new java.util.HashMap<>();
        MutableCode key = new MutableCode("OLD");
        byCode.put(key, "widget");                  // hash of "OLD" computed and stored NOW

        key.setCode("NEW");                         // the stored entry is not told

        assertEquals(1, byCode.size());
        assertEquals(null, byCode.get(key));                        // same object we inserted, now hashing as "NEW"
        assertEquals(false, byCode.containsKey(key));
        assertEquals(null, byCode.get(new MutableCode("NEW")));     // fresh key equal to the mutated one
        assertEquals(null, byCode.get(new MutableCode("OLD")));     // fresh key matching the shelf it was filed on

        boolean seenWhenWalking = false;
        for (MutableCode k : byCode.keySet()) {
            if (k == key) seenWhenWalking = true;
        }
        assertEquals(true, seenWhenWalking);                        // is the object still physically in the map?
    }
}

final class MutableCode {
    private String code;
    MutableCode(String code) { this.code = code; }
    void setCode(String code) { this.code = code; }

    @Override
    public boolean equals(Object obj) {
        if(this == obj) return true;
        if(!(obj instanceof MutableCode other)) return false;
        return code.equals(other.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return "MutableCode["+ this.code + "]";
    }
}