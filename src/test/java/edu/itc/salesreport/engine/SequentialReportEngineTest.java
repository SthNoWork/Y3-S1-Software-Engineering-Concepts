package edu.itc.salesreport.engine;

import edu.itc.salesreport.ingest.SalesDataGenerator;
import edu.itc.salesreport.ingest.TransactionParser;
import edu.itc.salesreport.model.BranchSummary;
import edu.itc.salesreport.model.MonthlyReport;
import edu.itc.salesreport.model.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.YearMonth;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Lab-04 starter kit: the generator, the parser, the aggregator and the sequential engine. */
class SequentialReportEngineTest {
    static final YearMonth MONTH = YearMonth.of(2026, 9);

    @Test
    void generatorWritesTheLab04Bytes(@TempDir Path dir) throws Exception {
        new SalesDataGenerator().generate(MONTH, 5_000, 42L, dir);
        assertEquals(90, DataFiles.list(MONTH, dir).size());
        byte[] bytes = Files.readAllBytes(dir.resolve("2026-09/PNH-2026-09-01.csv"));
        assertEquals("34643482e5342157df01971119d09030d40ca53e5f0381839f7ff43a97b44795",
                HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)));
    }

    @Test
    void sequentialEngineMatchesHandCalculation(@TempDir Path dir) throws IOException {
        Path month = Files.createDirectories(dir.resolve("2026-09"));
        Files.writeString(month.resolve("PNH-2026-09-01.csv"), TransactionParser.HEADER + """

                PNH,2026-09-01,PNH-000001,SKU-1001,Jasmine Rice 5kg,Grocery,2,6.50,0.00,KHQR
                PNH,2026-09-01,PNH-000001,SKU-2001,Bottled Water 1.5L,Beverages,3,0.60,0.18,KHQR
                PNH,2026-09-01,PNH-000002,SKU-5004,Power Bank 10000mAh,Electronics,1,18.90,1.89,CARD
                PNH,2026-09-01,PNH-000003,SKU-1001,Jasmine Rice 5kg,Grocery,-1,6.50,0.00,CASH
                """);
        MonthlyReport r = new SequentialReportEngine().generate(MONTH, dir);
        BranchSummary pnh = r.branches().getFirst();
        assertEquals(new BigDecimal("31.63"), pnh.revenue());
        assertEquals(new BigDecimal("2.07"), pnh.discounts());
        assertEquals(2, pnh.receipts());
        assertEquals(new BigDecimal("15.82"), pnh.averageBasket());
        assertEquals(new BigDecimal("14.62"), pnh.revenueByPayment().get(PaymentMethod.KHQR));
        assertEquals(new BigDecimal("13.00"), pnh.revenueByCategory().get("Grocery"));
        assertEquals("SKU-5004", pnh.topProducts().getFirst().sku());
        assertEquals(pnh.revenue(), r.chain().revenue());
        assertEquals(1, r.anomalies().size());
        assertEquals("INVALID PNH-2026-09-01.csv:5 quantity must be > 0", r.anomalies().getFirst());
    }

    @Test
    void mergingTwoHalvesGivesTheSameReport(@TempDir Path dir) throws IOException {
        new SalesDataGenerator().generate(MONTH, 50, 3L, dir);
        MonthAggregator all = new MonthAggregator();
        MonthAggregator first = new MonthAggregator();
        MonthAggregator second = new MonthAggregator();
        int i = 0;
        for (Path file : DataFiles.list(MONTH, dir)) {
            FileContent content = DataFiles.read(file);
            DataFiles.parse(content, all);
            DataFiles.parse(content, i++ % 2 == 0 ? first : second);
        }
        first.merge(second);
        assertEquals(all.toReport(MONTH), first.toReport(MONTH));
        assertEquals(first.toReport(MONTH), first.toReport(MONTH));
    }

    @Test
    void wrongHeaderIsAnError(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("PNH-2026-09-01.csv");
        Files.writeString(file, "not,a,sales,file\n");
        assertThrows(IOException.class, () -> DataFiles.read(file));
    }
}
