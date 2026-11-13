package com.orderdesk;

import com.orderdesk.catalog.Sku;
import com.orderdesk.io.OrderTextFile;
import com.orderdesk.order.Order;
import com.orderdesk.order.OrderLine;
import com.orderdesk.pricing.PercentOff;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 features")
class JUnitFeaturesTest {

    static int instancesCreated = 0;     // static field: one for all instances
    static int beforeEachRuns  = 0;      // static field: one for all instances
    int perInstance = 0;                 // instance field: one slot per object

    JUnitFeaturesTest() { instancesCreated++; }

    @BeforeEach
    void setUp() {
        beforeEachRuns++;
        perInstance++;
    }

    @AfterAll
    static void afterAll() {
        assertEquals(15, instancesCreated);      // how many times did JUnit call the constructor for this whole class?
        assertEquals(15, beforeEachRuns);
    }

    @Test
    void eachTestGetsAFreshInstanceA() {
        perInstance++;
        assertEquals(2, perInstance);
    }

    @Test
    void eachTestGetsAFreshInstanceB() {
        perInstance++;
        assertEquals(2, perInstance);
    }

    @Test
    void assertThrowsHandsBackTheException() {
        IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> new Sku(null));
        assertEquals("sku is required", ex1.getMessage());

        IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
                () -> new OrderLine(Sku.of("A-1"), 0, 100));
        assertEquals("quantity must be positive: 0", ex2.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {" a-1 ", "b-2", "C-3", "  d-4"})
    void skuCodesAreStrippedAndUpperCased(String raw) {
        Sku sku = Sku.of(raw);
        assertEquals(raw.strip().toUpperCase(Locale.ROOT), sku.code());
        assertFalse(sku.code().contains(" "));
    }

    @ParameterizedTest(name = "{0} cents at {1}% off → {2}")
    @CsvSource({
            "999, 33, 670",
            "100, 10, 90",
            "1, 50, 1",
            "99, 100, 0"
    })
    void percentOffRoundsInTheSellersFavour(long unitPriceCents, int percent, long expected) {
        assertEquals(expected, new PercentOff(percent).apply(unitPriceCents));
    }

    @ParameterizedTest
    @MethodSource("invalidLines")
    void invalidOrderLinesAreRejected(Sku sku, int quantity, long unitPriceCents, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new OrderLine(sku, quantity, unitPriceCents));
        assertEquals(expectedMessage, ex.getMessage());
    }

    static Stream<Arguments> invalidLines() {
        return Stream.of(
                Arguments.of(null,          1, 100L, "sku is required"),
                Arguments.of(Sku.of("A-1"), 0, 100L, "quantity must be positive: 0"),
                Arguments.of(Sku.of("A-1"), 1,  -5L, "unitPriceCents must be positive: -5")
        );
    }

    @Nested
    @DisplayName("with a temp dir")
    class WithTempDir {
        @Test
        void roundTripInAThrowawayDirectory(@TempDir Path dir) throws IOException {
            File f = dir.resolve("orders.txt").toFile();
            List<Order> orders = List.of(new Order("o-1", List.of(new OrderLine(Sku.of("A-1"), 2, 500))));
            OrderTextFile.write(orders, f);
            assertEquals(orders, OrderTextFile.read(f));
            assertEquals(true, Files.exists(dir));            // while the test is still running
        }
    }
}