package edu.itc.salesreport.engine;

import edu.itc.salesreport.model.BranchSummary;
import edu.itc.salesreport.model.MonthlyReport;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Turns branch totals into a MonthlyReport, matching MonthAggregator.toReport.
 * Call it only after all worker threads have finished.
 */
public final class ReportAssembler {
    private ReportAssembler() {}

    public static MonthlyReport assemble(
            YearMonth month,
            Map<String, BranchAccumulator> branches,
            List<String> invalidRows) {
        var anomalies = new ArrayList<String>(invalidRows);
        var chain = new BranchAccumulator();
        var summaries = new ArrayList<BranchSummary>();
        new TreeMap<>(branches).forEach((branch, acc) -> {
            summaries.add(acc.toSummary(branch));
            anomalies.addAll(MonthAggregator.spikes(branch, acc.dailyRevenue()));
            chain.merge(acc);
        });
        Collections.sort(anomalies);
        return new MonthlyReport(month, List.copyOf(summaries),
                chain.toSummary("CHAIN"), List.copyOf(anomalies));
    }
}
