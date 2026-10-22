package com.orderdesk;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ConstructionOrderTest {
    @Test
    void parentFinishesBeforeChildStarts() {
        Base.LOG.setLength(0);                 // empty the shared log
        new Child();
        assertEquals("Base.field Base.ctor Child.field Child.ctor", Base.LOG.toString().strip());
    }
}



class Base {
    static final StringBuilder LOG = new StringBuilder();
    String baseTag = log("Base.field");
    Base() { log("Base.ctor"); }
    static String log(String s) { LOG.append(s).append(' '); return s; }
}

class Child extends Base {
    String childTag = log("Child.field");
    Child() { super(); log("Child.ctor"); }
}