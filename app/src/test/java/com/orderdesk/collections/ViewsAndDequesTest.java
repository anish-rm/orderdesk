package com.orderdesk.collections;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ViewsAndDequesTest {

    @Test
    void unmodifiableIsAWindowAndCopyOfIsASnapshot() {
        List<String> tags = new ArrayList<>(List.of("a", "b"));
        List<String> view = Collections.unmodifiableList(tags);
        List<String> snap = List.copyOf(tags);

        assertEquals("UnmodifiableRandomAccessList", view.getClass().getSimpleName());
        assertEquals("List12", snap.getClass().getSimpleName());

        tags.add("c");                                   // write to the ORIGINAL only
        assertEquals(3, view.size());
        assertEquals(2, snap.size());
        assertEquals("c", view.get(2));

        Class<?> thrown = null;
        try { view.add("d"); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(UnsupportedOperationException.class, thrown);
        assertEquals(3, tags.size());                   // what the failed add did to the original

        thrown = null;
        try { view.iterator().remove(); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(UnsupportedOperationException.class, thrown);                        // remove() before next() — which check fires first?

        assertEquals(true, List.copyOf(snap) == snap);
        assertEquals(false, List.copyOf(tags) == tags);
        assertEquals(true, view.equals(tags));
    }

    @Test
    void orderOwnsItsLines() {
        List<OrderLine> mine = new ArrayList<>();
        mine.add(new OrderLine(Sku.of("PEN-001"), 2, 150));
        mine.add(new OrderLine(Sku.of("INK-001"), 1, 500));
        Order order = new Order("o-1", mine);

        assertEquals(800, order.totalCents());
        assertEquals("List12", order.lines().getClass().getSimpleName());

        mine.add(new OrderLine(Sku.of("PAD-001"), 10, 100));    // caller writes to ITS list
        assertEquals(2, order.lines().size());
        assertEquals(800, order.totalCents());
        assertEquals(true, order.lines().get(0) == mine.get(0));  // shallow or deep?

        Class<?> thrown = null;
        try { order.lines().clear(); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(UnsupportedOperationException.class, thrown);

        thrown = null;
        try { new Order("o-2", Arrays.asList(mine.get(0), null)); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(NullPointerException.class, thrown);                        // who rejects the null element?

        thrown = null;
        try { new Order("o-3", new ArrayList<>()); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(IllegalArgumentException.class, thrown);
    }

    @Test
    void arrayDequeIsARing() {
        Deque<String> d = new ArrayDeque<>();
        d.addLast("b");
        d.addLast("c");
        d.addFirst("a");
        d.push("z");
        assertEquals("[z, a, b, c]", d.toString());
        assertEquals("c", d.pollLast());
        assertEquals("z", d.pop());
        assertEquals("a", d.peek());
        assertEquals(2, d.size());

        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(1); stack.push(2); stack.push(3);
        assertEquals("[3, 2, 1]", stack.toString());

        Deque<Integer> queue = new ArrayDeque<>();
        queue.offer(1); queue.offer(2); queue.offer(3);
        assertEquals("[1, 2, 3]", queue.toString());
        assertEquals(1, queue.poll().intValue());

        Class<?> thrown = null;
        try { d.addLast(null); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(NullPointerException.class, thrown);

        Deque<String> linked = new LinkedList<>();
        linked.addLast(null);
        assertEquals(1, linked.size());
        assertEquals(null, linked.peekFirst());            // same answer as an EMPTY deque gives — that's the trap

        d.clear();
        assertEquals(null, d.poll());
        thrown = null;
        try { d.pop(); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(NoSuchElementException.class, thrown);
    }

    @Test
    void priorityQueueIsAHeapNotASortedList() {
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        pq.offer(7);
        pq.offer(3);
        pq.offer(9);
        pq.offer(1);
        pq.offer(3);                                       // duplicate priority
        assertEquals("[1, 3, 9, 7, 3]", pq.toString());                 // array order after the five sifts
        assertEquals(5, pq.size());                       // did the duplicate stay?
        assertEquals(1, pq.peek().intValue());

        assertEquals(1, pq.poll().intValue());
        assertEquals("[3, 3, 9, 7]", pq.toString());                 // array after ONE poll (last element sank from the root)

        List<Integer> drained = new ArrayList<>();
        while (!pq.isEmpty()) drained.add(pq.poll());
        assertEquals("[3, 3, 7, 9]", drained.toString());            // the only sorted output a heap gives

        Set<Integer> sorted = new TreeSet<>(List.of(7, 3, 9, 1, 3));
        assertEquals(4, sorted.size());

        Class<?> thrown = null;
        try { new PriorityQueue<Object>().offer(new Object()); } catch (RuntimeException e) { thrown = e.getClass(); }
        assertEquals(ClassCastException.class, thrown);                          // which check fires, and on which offer?

        PriorityQueue<Integer> max = new PriorityQueue<>(Comparator.reverseOrder());
        max.offer(7); max.offer(3); max.offer(9);
        assertEquals(9, max.peek().intValue());
    }
}