package edu.itc.salesreport.engine;

import edu.itc.salesreport.model.MonthlyReport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Lab-04 Challenge: async file tasks combined with CompletableFuture.thenCombine. */
public final class CompletableFutureReportEngine implements ReportEngine {
    private final int threads;

    public CompletableFutureReportEngine(int threads) {
        this.threads = threads;
    }

    @Override
    public MonthlyReport generate(YearMonth month, Path dataDir) {
        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            List<Path> files = DataFiles.list(month, dataDir);
            CompletableFuture<MonthAggregator> combined =
                    CompletableFuture.completedFuture(new MonthAggregator());
            for (Path file : files) {
                CompletableFuture<MonthAggregator> part = CompletableFuture.supplyAsync(() -> {
                    try {
                        return DataFiles.aggregateFile(file);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }, pool);
                combined = combined.thenCombine(part, (acc, p) -> {
                    acc.merge(p);
                    return acc;
                });
            }
            return combined.thenApply(agg -> agg.toReport(month)).join();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
