package com.orderdesk.collections;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
class IterationTest {
    @Test
    void removingAnEarlyElementInForEachThrowsAtTheNextCall() {
        List<String> names = new ArrayList<>(List.of("a", "b", "c", "d"));
        ConcurrentModificationException cme = assertThrows(ConcurrentModificationException.class, () -> {
            for (String n : names) {
                if (n.equals("a")) names.remove(n);
            }
        });
        StackTraceElement top = cme.getStackTrace()[0];
        assertEquals("checkForComodification", top.getMethodName());          // which method threw
        assertEquals("java.util.ArrayList$Itr", top.getClassName());           // fully qualified, with the nested-class separator
        assertEquals(3, names.size());                   // did the remove itself happen before the throw?
    }

    @Test
    void removingTheSecondToLastElementEndsTheLoopSilently() {
        List<String> names = new ArrayList<>(List.of("a", "b", "c", "d"));
        StringBuilder visited = new StringBuilder();
        for (String n : names) {
            visited.append(n);
            if (n.equals("c")) names.remove(n);
        }
        assertEquals("abc", visited.toString());           // which elements the loop saw
        assertEquals(List.of("a","b","d"), names);                 // contents after
    }

    @Test
    void removingTheLastElementThrows() {
        List<String> names = new ArrayList<>(List.of("a", "b", "c", "d"));
        assertEquals(true, isCmeThrown(names, "d"));        // true / false — write isCmeThrown as a small static helper: for-each, remove the given value, catch CME, return boolean
    }

    private static boolean isCmeThrown(List<String> names, String d) {
        try{
            for (String n : names) {
                if (n.equals("d")) names.remove(n);
            }
        }
        catch(ConcurrentModificationException ex){
            return true;
        }
        return false;
    }

    @Test
    void iteratorRemoveAndRemoveIfKeepTheCounterInSync() {
        List<Integer> viaIterator = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        Iterator<Integer> it = viaIterator.iterator();
        while (it.hasNext()) {
            if (it.next() % 2 == 0) it.remove();
        }
        assertEquals(List.of(1,3,5), viaIterator);

        List<Integer> viaRemoveIf = new ArrayList<>(List.of(1, 2, 3, 4, 5, 6));
        viaRemoveIf.removeIf(n -> n % 2 == 0);
        assertEquals(List.of(1,3,5), viaRemoveIf);

        assertThrows(IllegalStateException.class, () -> viaIterator.iterator().remove());   // remove() before any next()
    }

    @Test
    void setIsNotStructural() {
        List<String> names = new ArrayList<>(List.of("a", "b", "c"));
        for (String n : names) {
            if (n.equals("b")) names.set(1, "B");
        }
        assertEquals(List.of("a","B","c"), names);                 // and the fact that we got here = no CME
    }

    @Test
    void listOfIsImmutableAndNullHostile() {
        List<String> fixed = List.of("a", "b", "c");
        assertEquals("java.util.ImmutableCollections$ListN", fixed.getClass().getName());
        UnsupportedOperationException uoe = assertThrows(UnsupportedOperationException.class, () -> fixed.add("d"));
        assertEquals("uoe", uoe.getStackTrace()[0].getMethodName());      // the one-line factory
        assertThrows(UnsupportedOperationException.class, () -> fixed.set(0, "z"));
        assertThrows(NullPointerException.class, () -> List.of("a", null));
        assertThrows(NullPointerException.class, () -> fixed.contains(null));
    }

    @Test
    void arraysAsListIsAWindowOntoTheArray() {
        String[] tags = {"a", "b", "c"};
        List<String> view = Arrays.asList(tags);
        assertEquals("java.util.Arrays$ArrayList", view.getClass().getName());
        view.set(0, "X");
        assertEquals("X", tags[0]);
        tags[1] = "Y";
        assertEquals("Y", view.get(1));
        assertThrows(UnsupportedOperationException.class, () -> view.add("d"));
    }

    @Test
    void primitiveArrayBecomesOneElement() {
        int[] primitives = {1, 2, 3};
        Integer[] boxed = {1, 2, 3};
        assertEquals(1, Arrays.asList(primitives).size());
        assertEquals(3, Arrays.asList(boxed).size());
        assertEquals(1, List.of(primitives).size());
    }

    @Test
    void copyIsIndependentAndListsEqualByContents() {
        String[] tags = {"a", "b", "c"};
        List<String> copy = new ArrayList<>(Arrays.asList(tags));
        copy.set(0, "X");
        copy.add("d");
        assertEquals("a", tags[0]);
        assertEquals(3, tags.length);
        assertEquals(true, List.of("a", "b").equals(new ArrayList<>(List.of("a", "b"))));     // true / false
        assertEquals(true, List.of("a", "b").equals(Arrays.asList("a", "b")));                 // true / false
    }
}
