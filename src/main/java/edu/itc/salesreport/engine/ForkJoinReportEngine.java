package edu.itc.salesreport.engine;

import edu.itc.salesreport.model.MonthlyReport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.YearMonth;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/** Lab-04 Challenge: divide-and-conquer file aggregation with ForkJoinPool. */
public final class ForkJoinReportEngine implements ReportEngine {

    static final class FilesTask extends RecursiveTask<MonthAggregator> {
        private final List<Path> files;

        FilesTask(List<Path> files) {
            this.files = files;
        }

        @Override
        protected MonthAggregator compute() {
            if (files.size() <= 2) {
                MonthAggregator agg = new MonthAggregator();
                try {
                    for (Path file : files) {
                        agg.merge(DataFiles.aggregateFile(file));
                    }
                    return agg;
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
            int mid = files.size() / 2;
            FilesTask left = new FilesTask(files.subList(0, mid));
            FilesTask right = new FilesTask(files.subList(mid, files.size()));
            left.fork();
            MonthAggregator rightResult = right.compute();
            MonthAggregator leftResult = left.join();
            leftResult.merge(rightResult);
            return leftResult;
        }
    }

    @Override
    public MonthlyReport generate(YearMonth month, Path dataDir) {
        try {
            List<Path> files = DataFiles.list(month, dataDir);
            MonthAggregator total = ForkJoinPool.commonPool().invoke(new FilesTask(files));
            return total.toReport(month);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
