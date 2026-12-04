package edu.itc.salesreport.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import edu.itc.salesreport.ingest.SalesDataGenerator;
import edu.itc.salesreport.model.MonthlyReport;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoundedBufferTest {
    static final int PRODUCERS = 4;
    static final int CONSUMERS = 4;
    static final int ITEMS = 25_000;
    static final long POISON = -1L;

    @RepeatedTest(10)
    void everyItemArrivesExactlyOnce() {
        BoundedBuffer<Long> buffer = new BoundedBuffer<>(16);
        AtomicLong received = new AtomicLong();
        assertTimeoutPreemptively(Duration.ofSeconds(20), () -> {
            List<Thread> threads = new ArrayList<>();
            for (int p = 0; p < PRODUCERS; p++) {
                threads.add(Thread.ofPlatform().start(() -> {
                    try {
                        for (long i = 1; i <= ITEMS; i++) {
                            buffer.put(i);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            }
            List<Thread> consumers = new ArrayList<>();
            for (int c = 0; c < CONSUMERS; c++) {
                consumers.add(Thread.ofPlatform().start(() -> {
                    try {
                        for (Long x = buffer.take(); x != POISON; x = buffer.take()) {
                            received.addAndGet(x);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            }
            for (Thread t : threads) {
                t.join();
            }
            for (int c = 0; c < CONSUMERS; c++) {
                buffer.put(POISON);
            }
            for (Thread t : consumers) {
                t.join();
            }
        });
        long perProducer = (long) ITEMS * (ITEMS + 1) / 2;
        assertEquals(PRODUCERS * perProducer, received.get());
    }

    @RepeatedTest(5)
    void conditionBufferDeliversEveryItemExactlyOnce() {
        ConditionBuffer<Long> buffer = new ConditionBuffer<>(16);
        AtomicLong received = new AtomicLong();
        assertTimeoutPreemptively(Duration.ofSeconds(20), () -> {
            List<Thread> threads = new ArrayList<>();
            for (int p = 0; p < PRODUCERS; p++) {
                threads.add(Thread.ofPlatform().start(() -> {
                    try {
                        for (long i = 1; i <= ITEMS; i++) {
                            buffer.put(i);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            }
            List<Thread> consumers = new ArrayList<>();
            for (int c = 0; c < CONSUMERS; c++) {
                consumers.add(Thread.ofPlatform().start(() -> {
                    try {
                        for (Long x = buffer.take(); x != POISON; x = buffer.take()) {
                            received.addAndGet(x);
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }));
            }
            for (Thread t : threads) {
                t.join();
            }
            for (int c = 0; c < CONSUMERS; c++) {
                buffer.put(POISON);
            }
            for (Thread t : consumers) {
                t.join();
            }
        });
        long perProducer = (long) ITEMS * (ITEMS + 1) / 2;
        assertEquals(PRODUCERS * perProducer, received.get());
    }

    @Test
    void producerConsumerWithBoundedBufferEqualsSequential(@TempDir Path dir) throws Exception {
        YearMonth month = YearMonth.of(2026, 9);
        new SalesDataGenerator().generate(month, 100, 42L, dir);
        MonthlyReport expected = new SequentialReportEngine().generate(month, dir);

        BoundedBuffer<FileContent> queue = new BoundedBuffer<>(4);
        int consumersCount = 4;
        MonthlyReport actual;
        try (ExecutorService pool = Executors.newFixedThreadPool(consumersCount)) {
            List<Future<MonthAggregator>> parts = new ArrayList<>();
            for (int i = 0; i < consumersCount; i++) {
                parts.add(pool.submit(() -> {
                    MonthAggregator mine = new MonthAggregator();
                    while (true) {
                        FileContent c = queue.take();
                        if (c == FileContent.POISON) break;
                        DataFiles.parse(c, mine);
                    }
                    return mine;
                }));
            }
            try {
                for (Path f : DataFiles.list(month, dir)) {
                    queue.put(DataFiles.read(f));
                }
            } finally {
                for (int i = 0; i < consumersCount; i++) {
                    queue.put(FileContent.POISON);
                }
            }
            MonthAggregator total = new MonthAggregator();
            for (Future<MonthAggregator> p : parts) {
                total.merge(p.get());
            }
            actual = total.toReport(month);
        }
        assertEquals(expected, actual);
    }
}
