package com.orderdesk.io;

import com.orderdesk.catalog.Sku;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import com.orderdesk.order.OrderStatus;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderTextFileTest {

    private static List<Order> sample() {
        Order o1 = new Order("o-1", List.of(
                new OrderLine(Sku.of("A-1"), 2, 500),
                new OrderLine(Sku.of("B-2"), 1, 200)));
        Order o2 = new Order("o-2", List.of(
                new OrderLine(Sku.of("C-3"), 4, 125)), OrderStatus.PAID);
        return List.of(o1, o2);
    }

    @Test
    void writesOneLinePerOrder() throws IOException {
        File f = File.createTempFile("orders", ".txt");
        f.deleteOnExit();
        OrderTextFile.write(sample(), f);

        try (BufferedReader br = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
            assertEquals("o-1|N|A-1,2,500;B-2,1,200", br.readLine());          // exact first line
            assertEquals("o-2|P|C-3,4,125", br.readLine());          // exact second line
            assertEquals(null, br.readLine());          // after the last line
        }
    }

    @Test
    void readsBackEqualOrders() throws IOException {
        File f = File.createTempFile("orders", ".txt");
        f.deleteOnExit();
        OrderTextFile.write(sample(), f);

        List<Order> back = OrderTextFile.read(f);
        assertEquals(2, back.size());
        assertEquals(true, back.equals(sample()));      // records: equals by content
        assertEquals(OrderStatus.PAID, back.get(1).status());
        assertEquals(1200, back.get(0).totalCents());   // 2×500 + 1×200
    }

    @Test
    void closingTheOuterReaderClosesTheFile() throws IOException {
        File f = File.createTempFile("orders", ".txt");
        f.deleteOnExit();
        OrderTextFile.write(sample(), f);

        FileInputStream fis = new FileInputStream(f);
        BufferedReader br = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8));
        assertNotNull(br.readLine());
        br.close();
        assertThrows(IOException.class, () -> fis.read());           // the inner stream after the outer close
        br.close();                                   // second close: must not throw
    }
}