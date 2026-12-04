package edu.itc.salesreport.engine;

import edu.itc.salesreport.model.MonthlyReport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Lab-04 Task 3: one virtual thread per file. */
public final class VirtualThreadReportEngine implements ReportEngine {

    @Override
    public MonthlyReport generate(YearMonth month, Path dataDir) {
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<MonthAggregator>> futures = new ArrayList<>();
            for (Path file : DataFiles.list(month, dataDir)) {
                futures.add(pool.submit(() -> DataFiles.aggregateFile(file)));
            }
            MonthAggregator total = new MonthAggregator();
            for (Future<MonthAggregator> future : futures) {
                MonthAggregator part = future.get();
                total.merge(part);
            }
            return total.toReport(month);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("a file task failed", e.getCause());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted", e);
        }
    }
}
