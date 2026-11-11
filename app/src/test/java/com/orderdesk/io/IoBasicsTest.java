package com.orderdesk.io;

import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class IoBasicsTest {

    @Test
    void readContractAndBufferRetention() throws IOException {
        InputStream in = new ByteArrayInputStream(new byte[]{-128, 127});   // two bytes: -128 and 127
        assertEquals(128, in.read());                      // what read() reports for the byte -128
        assertEquals(127, in.read());                      // what read() reports for the byte 127
        assertEquals(-1, in.read());                      // nothing left

        InputStream five = new ByteArrayInputStream(new byte[]{1, 2, 3, 4, 5});
        byte[] buf = new byte[3];
        assertEquals(3, five.read(buf));
        assertEquals(2, five.read(buf));
        assertEquals(-1, five.read(buf));

        File h = File.createTempFile("orderdesk-io", ".bin");
        h.deleteOnExit();
        OutputStream out = new BufferedOutputStream(new FileOutputStream(h));   // internal byte[8192]
        out.write(new byte[3000]);
        out.write(new byte[3000]);
        assertEquals(0, h.length());                     // after two 3000-byte writes, no flush
        out.write(new byte[3000]);
        assertEquals(6000, h.length());                     // the third one doesn't fit
        out.write(new byte[8192]);
        assertEquals(17192, h.length());                     // a write as big as the buffer
        out.close();
        assertEquals(17192, h.length());                     // everything

        BufferedReader br = new BufferedReader(new StringReader("a\r\n\r\nb\r"));
        assertEquals("a", br.readLine());
        assertEquals("", br.readLine());                  // what sits between \r\n and \r\n
        assertEquals("b", br.readLine());
        assertEquals(null, br.readLine());

        File t = File.createTempFile("orderdesk-io", ".bin");
        t.deleteOnExit();
        long start = System.nanoTime();
        try (OutputStream raw = new FileOutputStream(t)) {
            for (int i = 0; i < 200_000; i++) raw.write(i);               // one kernel call per byte
        }
        long rawNanos = System.nanoTime() - start;
        start = System.nanoTime();
        try (OutputStream buffered = new BufferedOutputStream(new FileOutputStream(t))) {
            for (int i = 0; i < 200_000; i++) buffered.write(i);          // one kernel call per 8192 bytes
        }
        long bufferedNanos = System.nanoTime() - start;
        assertTrue(rawNanos / (double) bufferedNanos >= 4,               // your lower bound on the speed-up
                "raw " + rawNanos / 1_000_000 + " ms vs buffered " + bufferedNanos / 1_000_000 + " ms");
    }
}