package com.orderdesk.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

public class ErasureTest {
    @Test
    void declarationsKeepTypesInstancesLose() throws Exception {
        Box<String>  bs = new Box<>("a");
        Box<Integer> bi = new Box<>(1);
        assertEquals(true,   bs.getClass() == bi.getClass());                                        // boolean
        assertEquals("T", Box.class.getTypeParameters()[0].getName());                            // type variable's name
        assertEquals("T", Box.class.getDeclaredField("value").getGenericType().getTypeName());    // from Signature
        assertEquals("java.lang.Object", Box.class.getDeclaredField("value").getType().getName());               // erased type, fully qualified
        assertEquals("java.lang.Object", Box.class.getMethod("get").getReturnType().getName());                  // erased return type, fully qualified
    }

    @Test void arraysRememberOnlyTheErasedElementType() {
        @SuppressWarnings("unchecked")
        Box<String>[] boxes = (Box<String>[]) new Box<?>[2];
        boxes[0] = new Box<>("a");
        assertEquals("Box", boxes.getClass().getComponentType().getSimpleName());   // what the array records as element type

        Object[] view = boxes;
        try {
            view[1] = "not a box";
            fail("store should have been rejected");
        } catch (ArrayStoreException e) {
            assertEquals("java.lang.String", e.getMessage());                                    // exact message
        }

        view[1] = new Box<Integer>(1);          // compiles and runs: the array checks "Box", not "<String>"
        Box<?> smuggled = (Box<?>) view[1];
        assertEquals(1, smuggled.get());       // the value that got in
    }
// PREDICT (comment out, state javac's exact error, uncomment once to confirm, re-comment):
//    no we cannot create T[] array
//   static <T> T[] make(int n) { return new T[n]; }
//    we cannot check instanceof Box<T> only Box<?> or Box
//   boolean b = boxes instanceof Box<String>[];
}
