package com.orderdesk.io;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import com.orderdesk.order.OrderStatus;
import com.orderdesk.repo.InMemoryRepository;
import com.orderdesk.repo.Repository;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class OrderExporterTest {
    private static List<Order> sample() {
        Order o1 = new Order("o-1", List.of(
                new OrderLine(Sku.of("A-1"), 2, 500),
                new OrderLine(Sku.of("B-2"), 1, 200)));
        Order o2 = new Order("o-2", List.of(
                new OrderLine(Sku.of("C-3"), 4, 125)), OrderStatus.PAID);
        Order o3 = new Order("o-3", List.of(
                new OrderLine(Sku.of("D-4"), 5, 125)), OrderStatus.PAID);
        return List.of(o1, o2);
    }

    @Test
    void exportsOnlyPaidOrdersSortedByIdInOneWrite() throws IOException {
        FakeOrderSink sink = new FakeOrderSink();
        Repository<Order, String> repo = new InMemoryRepository<>();
        repo.save(new Order("o-1", List.of(
                new OrderLine(Sku.of("A-1"), 2, 500),
                new OrderLine(Sku.of("B-2"), 1, 200))));
        repo.save(new Order("o-2", List.of(
                new OrderLine(Sku.of("C-3"), 4, 125)), OrderStatus.PAID));
        repo.save(new Order("o-3", List.of(
                new OrderLine(Sku.of("D-4"), 5, 125)), OrderStatus.PAID));

        OrderExporter oe = new OrderExporter(repo, sink);
        int size = oe.exportPaid();

        assertEquals(2,size);
        assertEquals(1, sink.writes.size());
        List<String> orderIdsWritten = sink.writes.get(0).stream()
                        .map(Order::id)
                        .toList();
        assertEquals(List.of("o-2","o-3"), orderIdsWritten);
    }

    @Test
    void returnsZeroAndWritesNothingWhenNoPaidOrders() throws IOException{
        FakeOrderSink sink = new FakeOrderSink();
        Repository<Order, String> repo = new InMemoryRepository<>();
        repo.save(new Order("o-1", List.of(
                new OrderLine(Sku.of("A-1"), 2, 500),
                new OrderLine(Sku.of("B-2"), 1, 200))));
        repo.save(new Order("o-2", List.of(
                new OrderLine(Sku.of("C-3"), 4, 125))));
        repo.save(new Order("o-3", List.of(
                new OrderLine(Sku.of("D-4"), 5, 125))));


        OrderExporter oe = new OrderExporter(repo, sink);
        int size = oe.exportPaid();

        assertEquals(size,0);
        assertEquals(0, sink.writes.size());
    }

    @Test
    void sinkFailurePropagatesUnchanged() throws IOException{
        FakeOrderSink sink = new FakeOrderSink();
        Repository<Order, String> repo = new InMemoryRepository<>();
        repo.save(new Order("o-1", List.of(
                new OrderLine(Sku.of("A-1"), 2, 500),
                new OrderLine(Sku.of("B-2"), 1, 200))));
        repo.save(new Order("o-2", List.of(
                new OrderLine(Sku.of("C-3"), 4, 125)), OrderStatus.PAID));
        sink.failWith = new IOException("disk full");

        var ex = assertThrows(IOException.class,() -> new OrderExporter(repo,sink).exportPaid());
        assertSame(sink.failWith, ex);
    }
}
