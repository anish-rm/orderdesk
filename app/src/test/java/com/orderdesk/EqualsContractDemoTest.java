package com.orderdesk;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class EqualsContractDemoTest {
    @Test
    void asymmetricEqualsMakesContainsDirectionDependent() {
        CaseInsensitiveCode cic = new CaseInsensitiveCode("AB-12");
        String plain = "ab-12";

        assertEquals(true, cic.equals(plain));
        assertEquals(false, plain.equals(cic));

        List<Object> hasString = new ArrayList<>();
        hasString.add(plain);
        List<Object> hasCode = new ArrayList<>();
        hasCode.add(cic);

        assertEquals(true, hasString.contains(cic));
        assertEquals(false, hasCode.contains(plain));
    }
}

final class CaseInsensitiveCode {
    private final String code;
    CaseInsensitiveCode(String code) { this.code = code; }

    @Override
    public boolean equals(Object o) {
        if (o instanceof CaseInsensitiveCode other) return code.equalsIgnoreCase(other.code);
        if (o instanceof String s)                   return code.equalsIgnoreCase(s);   // the sin
        return false;
    }
}