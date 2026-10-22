package com.orderdesk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DispatchTest {
    @Test
    void methodGoesByObject_fieldGoesByDeclaredType() {
        Parent p = new Kid();
        assertEquals("kid", p.who());        // instance method
        assertEquals("parent-label", p.label);        // field
    }

    @Test
    void overloadGoesByDeclaredArgumentType() {
        Picker picker = new Picker();
        Kid kid = new Kid();
        Parent asParent = kid;
        Object asObject = kid;
        assertEquals("Kid", picker.pick(kid));
        assertEquals("Parent", picker.pick(asParent));
        assertEquals("Object", picker.pick(asObject));
    }
}


//
class Picker {
    String pick(Object o) { return "Object"; }
    String pick(Parent p) { return "Parent"; }
    String pick(Kid k)    { return "Kid"; }
}
//
class Parent {
    String label = "parent-label";
    String who() { return "parent"; }
}

class Kid extends Parent {
    String label = "kid-label";
    @Override String who() { return "kid"; }
}