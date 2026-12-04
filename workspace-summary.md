# Workspace Summary

## Stack & Commands
- **Runtime & Build:** OpenJDK 25.0.5, Apache Maven 3.10.1, JavaFX `25.0.4`, JUnit `6.1.3`, JaCoCo `0.8.15`, Spring Boot `3.4.1` (`sales-web/`)
- **Build & Verify:** `mvn -q verify`
- **Run MVVM Desktop (Primary + Dashboard):** `mvn -q javafx:run`
- **Generate Lab-04/05 Data:** `java -cp target/classes edu.itc.salesreport.ingest.SalesDataGenerator 2026-09 5000 42 data`
- **Lab-04 Runners:** `java -cp target/classes edu.itc.salesreport.ReportMain data 2026-09` | `...FirstThreads` | `...bench.SleepExperiment` | `...bench.SpeedupBenchmark`
- **Lab-05 Runners:** `java -cp target/classes edu.itc.salesreport.engine.LostUpdateExperiment unsafe|sync|atomic 20 8 50` | `...TotalsTiming 2000` | `...EngineTiming 2000 8` | `...DeadlockDemo broken|fixed`

## Architecture & Boundaries
- `src/main/java/edu/itc/salesreport/model/`: Toolkit-free canonical records (`SaleTransaction`, `ProductTotal`, `BranchSummary`, `MonthlyReport`, `PaymentMethod`).
- `src/main/java/edu/itc/salesreport/ingest/`: Toolkit-free CSV parser, month/branch reader, and `SplittableRandom` data generator.
- `src/main/java/edu/itc/salesreport/engine/`: Lab-04 engines (`Sequential`, `Pool`, `VirtualThread`, `ProducerConsumer`, `ForkJoin`, `CompletableFuture`), Lab-05 shared-state/sync classes (`RunningTotals`, `SynchronizedRunningTotals`, `AtomicRunningTotals`, `SharedBranchTotals`, `SharedTotalsReportEngine`, `BranchLedger`, `RevenueCorrections`, `BoundedBuffer`, `ConditionBuffer`), and `DefaultSalesAggregator`.
- `src/main/java/edu/itc/salesreport/bench/`: Lab-04 benchmarks (`SleepExperiment`, `SpeedupBenchmark`).
- `src/main/java/edu/itc/salesreport/ui/`: Lab-03 MVVM (`ReportViewModel` using `javafx.base` only, `Command`, `SummarySource`, `BackgroundJobs`, `ReportView`, `DashboardView`, `ReportViewerApp`, `LoadBenchmarkApp`) + Lab-02 MVC/MVP views.
- `src/test/java/edu/itc/salesreport/`: Headless JUnit 6 suites for Labs 02–05 + architecture guards (`ViewModelImportsTest`, `UiIndependenceTest`).
- `lab02/`, `lab03/`, `lab04/`, `lab05/`: Lab deliverables, measurements, dumps, diagrams, and screenshots.

## File Map
- `pom.xml`: Root Maven config (`0.3.0-SNAPSHOT`), JavaFX 25.0.4, JUnit 6.1.3, JaCoCo 0.8.15.
- `src/main/java/edu/itc/salesreport/model/*`: Canonical domain records (`SaleTransaction.revenue()`, `BranchSummary.averageBasket()`, `MonthlyReport`).
- `src/main/java/edu/itc/salesreport/ingest/SalesDataGenerator.java`: Deterministic `SplittableRandom` CSV generator.
- `src/main/java/edu/itc/salesreport/engine/DataFiles.java` & `MonthFiles.java`: Thread-safe file listing, reading, and parsing helpers.
- `src/main/java/edu/itc/salesreport/engine/BranchAccumulator.java` & `MonthAggregator.java`: Thread-confined accumulators + `merge()`.
- `src/main/java/edu/itc/salesreport/engine/*ReportEngine.java`: `Sequential`, `Pool`, `VirtualThread`, `ProducerConsumer`, `ForkJoin`, `CompletableFuture`, `SharedTotals`.
- `src/main/java/edu/itc/salesreport/engine/*RunningTotals.java`: `Unsafe`, `Synchronized`, `Atomic` (`LongAdder` + `AtomicReference` + `ConcurrentHashMap.merge`).
- `src/main/java/edu/itc/salesreport/engine/RevenueCorrections.java` & `BranchLedger.java`: `moveBroken` vs ordered-lock `move`.
- `src/main/java/edu/itc/salesreport/engine/BoundedBuffer.java` & `ConditionBuffer.java`: Custom blocking queues (`wait`/`notifyAll` and `ReentrantLock`/`Condition`).
- `src/main/java/edu/itc/salesreport/ui/ReportViewModel.java`: MVVM ViewModel (`javafx.base` only).
- `src/test/java/edu/itc/salesreport/engine/*Test.java`: `SequentialReportEngineTest`, `EngineEqualityTest`, `ChallengeEnginesTest`, `RunningTotalsTest`, `SharedTotalsReportEngineTest`, `RevenueCorrectionsTest`, `BoundedBufferTest`.
- `src/test/java/edu/itc/salesreport/ui/*Test.java`: `ReportViewModelTest`, `ViewModelImportsTest`.

## Symbol Index
- `ReportEngine.generate(YearMonth, Path) -> MonthlyReport` (`ReportEngine.java:9`)
- `PoolReportEngine.generate(YearMonth, Path) -> MonthlyReport` (`PoolReportEngine.java:21-43`)
- `ProducerConsumerReportEngine.generate(YearMonth, Path) -> MonthlyReport` (`ProducerConsumerReportEngine.java:27-60`)
- `SharedTotalsReportEngine.generate(YearMonth, Path) -> MonthlyReport` (`SharedTotalsReportEngine.java:36-67`)
- `RevenueCorrections.move(BranchLedger, BranchLedger, BigDecimal) -> void` (`RevenueCorrections.java:20-35`)
- `BoundedBuffer.put(T) / take() -> T` (`BoundedBuffer.java:16-30`)
- `ConditionBuffer.put(T) / take() -> T` (`ConditionBuffer.java:21-46`)
- `ReportViewModel(SummarySource, BackgroundJobs, Clock)` (`ReportViewModel.java:70-118`)
