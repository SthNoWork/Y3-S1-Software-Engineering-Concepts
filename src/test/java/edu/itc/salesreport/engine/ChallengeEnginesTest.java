package edu.itc.salesreport.engine;

import edu.itc.salesreport.ingest.SalesDataGenerator;
import edu.itc.salesreport.model.MonthlyReport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Timeout(value = 20, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class ChallengeEnginesTest {
    static final YearMonth MONTH = YearMonth.of(2026, 9);
    @TempDir static Path data;
    @TempDir static Path broken;
    static MonthlyReport expected;

    @BeforeAll
    static void generate() throws IOException {
        new SalesDataGenerator().generate(MONTH, 200, 42L, data);
        Files.writeString(data.resolve("2026-09/PNH-2026-09-05.csv"),
                "PNH,2026-09-05,PNH-999999,SKU-1001,Jasmine Rice 5kg,Grocery,0,6.50,0.00,CASH\n",
                StandardOpenOption.APPEND);
        expected = new SequentialReportEngine().generate(MONTH, data);

        new SalesDataGenerator().generate(MONTH, 50, 1L, broken);
        Files.writeString(broken.resolve("2026-09/REP-2026-09-02.csv"), "garbage\n");
    }

    @Test
    void forkJoinEngineEqualsSequential() {
        assertEquals(expected, new ForkJoinReportEngine().generate(MONTH, data));
    }

    @Test
    void forkJoinEngineFailsOnBadFile() {
        UncheckedIOException e = assertThrows(UncheckedIOException.class,
                () -> new ForkJoinReportEngine().generate(MONTH, broken));
        assertInstanceOf(IOException.class, e.getCause());
    }

    @Test
    void completableFutureEngineEqualsSequential() {
        assertEquals(expected, new CompletableFutureReportEngine(4).generate(MONTH, data));
    }

    @Test
    void completableFutureEngineFailsOnBadFile() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> new CompletableFutureReportEngine(4).generate(MONTH, broken));
        assertInstanceOf(UncheckedIOException.class, e.getCause());
        assertInstanceOf(IOException.class, e.getCause().getCause());
    }
}
