# OrderDesk

A small order-management domain built in modern Java as a hands-on learning project. Every feature of the language that I studied is exercised against one consistent problem space: SKUs, products, orders, discounts, inventory, reports, and file export. The test suite doubles as a set of executable notes, so most of what I learned lives in `app/src/test`.

- **Language:** Java 25 (records, sealed interfaces, pattern matching for `switch`, unnamed variables, virtual threads)
- **Build:** Gradle 9.8 with the Kotlin DSL and a version catalog
- **Tests:** JUnit Jupiter 6
- **Dependencies:** Guava, used only to demonstrate classpath behaviour

## Table of contents

- [Getting started](#getting-started)
- [Project layout](#project-layout)
- [Domain model](#domain-model)
- [Learning tracks](#learning-tracks)
- [Runnable experiments](#runnable-experiments)
- [Design notes](#design-notes)
- [Known rough edges](#known-rough-edges)

## Getting started

You need a JDK 25 on your `PATH`, or let the Gradle toolchain download one for you through the Foojay resolver that is already configured in `settings.gradle.kts`.

```bash
# run the whole test suite
./gradlew test

# run one test class
./gradlew test --tests 'com.orderdesk.inventory.InventoryTest'

# build a runnable jar (Main-Class is set in the manifest)
./gradlew jar
java -jar app/build/libs/app.jar

# or run through the application plugin
./gradlew run
```

On Windows use `gradlew.bat` in place of `./gradlew`.

Some tests write small timing logs into `app/build/`. They are ignored by git and are safe to delete.

## Project layout

```
orderdesk/
├── app/
│   ├── build.gradle.kts          # application plugin, Java 25 toolchain, JUnit platform
│   └── src/
│       ├── main/java/com/orderdesk/
│       │   ├── catalog/          # Sku, Product
│       │   ├── inventory/        # Inventory, InsufficientStockException
│       │   ├── io/               # OrderTextFile, OrderSink, FileOrderSink, OrderExporter
│       │   ├── jvm/              # MemoryLab (heap and stack experiments)
│       │   ├── modern/           # Quote vs LegacyQuote, Tier
│       │   ├── order/            # Order, OrderLine, OrderStatus, OrderEvent hierarchy, OrderTransitions
│       │   ├── pricing/          # Discount sealed hierarchy
│       │   ├── repo/             # Repository, Identifiable, InMemoryRepository
│       │   ├── reports/          # Reports (stream-based aggregation)
│       │   ├── util/             # Compare, LruCache, BoundedBuffer
│       │   ├── Main.java
│       │   └── OrderDeskException.java
│       └── test/java/com/orderdesk/
│           ├── catalog/  collections/  concurrency/  inventory/  io/
│           ├── jvm/  lambdas/  modern/  order/  pricing/  repo/
│           ├── reports/  streams/  util/
│           └── *.java            # cross-cutting language tests (exceptions, dispatch, JUnit)
├── gradle/
│   ├── libs.versions.toml        # dependency versions
│   └── wrapper/
├── settings.gradle.kts
├── gradlew / gradlew.bat
└── README.md
```

## Domain model

### Catalog

- **`Sku`** is a record wrapping a normalised code. The compact constructor strips whitespace, rejects blanks and internal spaces, and upper-cases with `Locale.ROOT`. It implements `Comparable<Sku>` so SKUs sort naturally in `TreeMap` and streams.
- **`Product`** is a final class with identity defined by its SKU. It implements `Identifiable<Sku>` so it can live in a `Repository`.

### Orders

- **`OrderLine`** is a record of SKU, quantity, and unit price in cents. It validates positive quantity and price and computes a line total, optionally through a `Discount`.
- **`Order`** is a record of id, an immutable list of lines, and an `OrderStatus`. `List.copyOf` in the compact constructor protects against the caller mutating the list afterwards. A two-argument constructor defaults the status to `NEW`.
- **`OrderStatus`** is an enum with single-letter codes for file persistence, a `BY_CODE` lookup map, `isTerminal()`, and `canTransitionTo()` for the allowed state machine: `NEW → PAID | CANCELLED`, `PAID → SHIPPED | CANCELLED`, `SHIPPED → DELIVERED`.
- **`OrderEvent`** is a sealed interface permitting `Paid`, `Shipped`, `Delivered`, and `Cancelled`, each a record in its own file.
- **`OrderTransitions.apply(status, event)`** uses a pattern `switch` over the sealed events to produce the next status or throw on an illegal move. `Order.apply(event)` returns a new `Order` rather than mutating.

### Pricing

- **`Discount`** is a sealed interface permitting `PercentOff`, `AmountOff`, `NoDiscount`, and `Combo`. It declares `apply(long cents)` and `name()`, and provides a default `describe()`.
- **`NoDiscount`** is a singleton exposed through `Discount.none()`.
- **`Combo`** implements both `Discount` and `Stackable`, and resolves the resulting default-method diamond explicitly.

### Inventory

- **`Inventory`** is backed by a `ConcurrentHashMap<Sku, Integer>`. `add` uses `merge`; `reserve` uses `compute` so the availability check and the decrement happen atomically. A failed reserve throws `InsufficientStockException` and leaves the map untouched, including never creating a key for an unknown SKU.
- **`InsufficientStockException`** extends the unchecked `OrderDeskException` and carries the SKU, requested, and available quantities.

### Repository

- **`Repository<T extends Identifiable<ID>, ID>`** defines `save`, `findById` returning `Optional`, `findAll`, `existsById`, `deleteById`, and `count`.
- **`InMemoryRepository`** is a `HashMap` implementation used in tests and by the exporter.

### Reports

`Reports` is a collection of static stream pipelines: quantity per SKU into a `TreeMap`, total revenue, largest order, and top-N SKU codes. A loop-based variant exists alongside the stream version for comparison.

### IO

- **`OrderTextFile`** writes and reads orders as one pipe-delimited line each, for example `o-1|N|A-1,2,500;B-2,1,200`. The `Path` overloads are primary and use `Files.newBufferedWriter` and `Files.lines`; the `File` overloads delegate to them.
- **`OrderSink`** is a one-method interface. `FileOrderSink` implements it over `OrderTextFile`.
- **`OrderExporter`** pulls `PAID` orders from a `Repository`, sorts by id, and hands them to a sink in a single write, returning the count. Tests use a `FakeOrderSink` to capture writes and inject failures.

### Utilities

- **`Compare.max`** is a bounded generic method used to explore erasure and wildcards.
- **`LruCache`** wraps an access-ordered `LinkedHashMap` and overrides `removeEldestEntry`.
- **`BoundedBuffer`** is a ring buffer guarded by a `ReentrantLock` with separate `notFull` and `notEmpty` conditions.

## Learning tracks

The tests are grouped by topic. Each file is written so the assertions state the fact being learned, often with a comment about what I predicted before running it.

| Track | Test classes | What they cover |
|---|---|---|
| Object basics | `SkuTest`, `ProductTest`, `EqualsContractDemoTest`, `HashingFailureTest`, `RecordLimitsTest`, `BridgeTest` | `equals`/`hashCode` contract, what breaks when hashing is inconsistent, record restrictions, bridge methods from generics |
| Inheritance and dispatch | `DispatchTest`, `ConstructionOrderTest`, `ChainingTest`, `CastingTest`, `NestedClassesTest` | static vs dynamic dispatch, constructor and initialiser order, casts, inner and nested classes |
| Exceptions | `ExceptionTreeTest`, `FinallyTest`, `StackTraceTest`, `ResourceTest`, `InsufficientStockExceptionTest` | checked vs unchecked, `finally` semantics, suppressed exceptions, try-with-resources close order |
| Generics | `CompareTest`, `ErasureTest`, `WildcardTest`, `HeapPollutionTest` | bounded types, erasure, PECS wildcards, heap pollution with varargs |
| Collections | `ListsTest`, `MapsTest`, `IterationTest`, `ViewsAndDequesTest`, `LruCacheTest` | `ArrayList` vs `LinkedList`, `HashMap` vs `TreeMap`, fail-fast iterators, views, `ArrayDeque`, LRU eviction |
| Lambdas and streams | `LambdasTest`, `FunctionalTest`, `StreamsTest`, `CollectorsTest`, `ParallelAndToMapTest`, `ReportsTest` | functional interfaces, method references, laziness, collectors, `toMap` collisions, parallel pitfalls |
| Modern Java | `QuoteTest`, `OrderEventTest`, `OrderStatusTest`, `DiscountTest`, `ComboTest` | records, sealed types, pattern `switch`, enums with behaviour, default-method diamonds |
| IO and NIO | `IoBasicsTest`, `OrderTextFileTest`, `NioTest`, `OrderExporterTest` | stream decorators, buffering, `Path` semantics, `Files` exceptions, file descriptor leaks from unclosed `Files.lines` |
| JVM | `InitOrderTest`, `ClasspathTest` | which uses trigger class initialisation, failed `<clinit>` poisoning a class, which dependency scopes reach the test classpath |
| Concurrency | `RacingCounterTest`, `AtomicsTest`, `WaitNotifyTest`, `ExecutorBasicsTest`, `CompletableFutureTest`, `InventoryTest`, `BoundedBufferTest` | lost updates, `synchronized`, `AtomicInteger` vs `LongAdder`, `wait`/`notifyAll`, thread states, executors and shutdown, `CompletableFuture` composition and failure, condition variables |
| JUnit itself | `JUnitFeaturesTest` | per-test instances, lifecycle hooks, `assertThrows`, parameterised sources, `@Nested`, `@TempDir` |

## Runnable experiments

A few classes have a `main` method because the behaviour is easier to observe in a live JVM than to assert in a test. Run them from your IDE or with `java -cp` against the compiled test classes.

| Class | Arguments | What to watch |
|---|---|---|
| `jvm.MemoryLab` | `limits`, `oom`, `depth` | max heap, catching `OutOfMemoryError`, stack depth before `StackOverflowError` |
| `concurrency.RaceRun` | iteration count | how many increments two unsynchronised threads lose |
| `concurrency.StopRun` | none | whether a worker ever sees a stop flag without `volatile` |
| `concurrency.DeadlockRun` | `deadlock`, `ordered`, `trylock` | a real deadlock to inspect with `jcmd <pid> Thread.print`, and two ways to avoid it |
| `concurrency.VirtualRun` | `platform`, `virtual` | ten thousand sleeping tasks on platform threads vs virtual threads |

## Design notes

- **Immutability by default.** Records with defensive copies, `List.copyOf`, and event-driven transitions that return new objects keep the domain free of hidden state changes.
- **Sealed hierarchies plus pattern `switch`.** `OrderEvent` and `Discount` are closed sets, so the compiler checks that every case is handled and no `default` branch is needed.
- **Money is `long` cents.** No floating point anywhere in pricing.
- **Thread safety where it matters.** `Inventory` relies on `ConcurrentHashMap.compute` for atomic check-and-decrement rather than external locking. `BoundedBuffer` shows the explicit lock-and-condition alternative.
- **Tests as documentation.** Timing-sensitive tests log their measurements to `app/build/` instead of asserting on them, so the suite stays deterministic while the numbers remain available to read.

## Known rough edges

These are deliberate leftovers from the learning process rather than production code.

- `OrderTextFile.read` throws `ArrayIndexOutOfBoundsException` on a malformed line instead of a descriptive parse error.
- A few concurrency tests use fixed sleeps to reach a thread state before asserting on it. They pass reliably on a normal machine but could flake under heavy load.
- `JUnitFeaturesTest` hard-codes the expected number of test instances, so adding a test there requires updating that count.
- File descriptor counting tests cast to `com.sun.management.UnixOperatingSystemMXBean` and will not run on Windows.
