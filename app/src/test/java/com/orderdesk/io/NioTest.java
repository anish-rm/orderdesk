package com.orderdesk.io;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.sun.management.UnixOperatingSystemMXBean;

import static org.junit.jupiter.api.Assertions.*;

class NioTest {

    @Test
    void pathsAreNamesNotFiles() {
        Path p = Path.of("data", "2026", "orders.txt");

        assertEquals("data/2026/orders.txt", p.toString());
        assertEquals("orders.txt", p.getFileName().toString());
        assertEquals("data/2026", p.getParent().toString());
        assertEquals(3, p.getNameCount());
        assertEquals(null, p.getRoot());                                   // null or a Path?
        assertFalse(Files.exists(p));                                    // given: nothing created, first syscall of the test

        Path messy = Path.of("data/./2026/../2026/orders.txt");
        assertEquals(false, messy.equals(p));
        assertEquals(true, messy.normalize().equals(p));

        assertEquals("../archive/old.txt", Path.of("data/2026").relativize(Path.of("data/archive/old.txt")).toString());
        assertEquals("/etc/hosts", Path.of("data").resolve("/etc/hosts").toString());
        assertEquals(false, Path.of("data").resolve("orders.txt").isAbsolute());
    }

    @Test
    void filesOperationsThrowInsteadOfReturningFalse() throws IOException {
        Path tmp     = Files.createTempDirectory("orderdesk");
        Path reports = tmp.resolve("2026/reports");                       // tmp exists; "2026" does not

        assertThrows(NoSuchFileException.class, () -> Files.createDirectory(reports));
        Files.createDirectories(reports);
        Files.createDirectories(reports);                                 // given: second call is fine
        assertThrows(FileAlreadyExistsException.class, () -> Files.createDirectory(reports));

        Path log = reports.resolve("events.log");
        Files.writeString(log, "event 1\n");
        Files.writeString(log, "event 2\n");
        assertEquals(List.of("event 2"), Files.readAllLines(log));
        Files.writeString(log, "event 3\n", StandardOpenOption.APPEND);
        assertEquals(2, Files.readAllLines(log).size());
        assertEquals("event 2\nevent 3\n", Files.readString(log));                        // write the \n's out
        assertThrows(NoSuchFileException.class, () -> Files.writeString(reports.resolve("missing/x.log"), "x"));
        assertThrows(FileAlreadyExistsException.class, () -> Files.writeString(log, "x", StandardOpenOption.CREATE_NEW));

        Path copy = reports.resolve("events-copy.log");
        Files.copy(log, copy);
        assertThrows(FileAlreadyExistsException.class, () -> Files.copy(log, copy));
        Path moved = Files.move(copy, reports.resolve("events-moved.log"));
        assertEquals(false, Files.exists(copy));
        assertThrows(DirectoryNotEmptyException.class, () -> Files.delete(reports));
        assertEquals(false, Files.deleteIfExists(copy));

        Files.delete(moved);                                              // cleanup, innermost first
        Files.delete(log);
        Files.delete(reports);
        Files.delete(reports.getParent());
        Files.delete(tmp);
        assertFalse(Files.exists(tmp));
    }

    @Test
    void unclosedFilesLinesLeaksOneDescriptorPerCall() throws IOException {   // 🧪 FE#9
        Path tmp    = Files.createTempDirectory("orderdesk");
        Path orders = tmp.resolve("orders.txt");
        Files.write(orders, List.of("O-1|N|A,1,100", "O-2|P|B,2,200", "O-3|N|C,3,300"));
        try (Stream<String> warmUp = Files.lines(orders)) { warmUp.count(); }   // loads the stream classes once, so class loading cannot disturb the counts below
        long before = openFds();

        List<String> all = Files.readAllLines(orders);
        assertEquals(3, all.size());
        assertEquals(0, openFds() - before);

        Stream<String> leaked = Files.lines(orders);
        long news = leaked.filter(line -> line.contains("|N|")).count();
        assertEquals(2, news);
        assertEquals(1, openFds() - before);                              // after the terminal operation
        leaked.close();
        assertEquals(0, openFds() - before);

        List<Stream<String>> kept = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Stream<String> s = Files.lines(orders);
            s.count();
            kept.add(s);
        }
        assertEquals(50, openFds() - before);
        for (Stream<String> s : kept) s.close();

        for (int i = 0; i < 50; i++) {
            try (Stream<String> s = Files.lines(orders)) { s.count(); }
        }
        assertEquals(0, openFds() - before);

        Files.delete(orders);
        Files.delete(tmp);
    }

    private static long openFds() {
        UnixOperatingSystemMXBean os = (UnixOperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        return os.getOpenFileDescriptorCount();
    }
}