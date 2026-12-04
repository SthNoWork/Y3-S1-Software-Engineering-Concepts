# Lab-04: Multithreaded Design Structures

**Branch:** `lab-04` · **Tag:** `lab-04`  
**Pull Request:** `Lab-04 – <Team Name>`

---

## 1. Files Added / Updated in Lab-04

| Path | Task | Author | Purpose |
| :--- | :--- | :--- | :--- |
| `src/main/java/edu/itc/salesreport/model/*` | Setup | Team | Canonical domain records (`PaymentMethod`, `SaleTransaction`, `ProductTotal`, `BranchSummary`, `MonthlyReport`) |
| `src/main/java/edu/itc/salesreport/ingest/*` | Setup | Team | `InvalidRowException`, `TransactionParser`, `CsvTransactionParser`, `SalesDataGenerator` |
| `src/main/java/edu/itc/salesreport/engine/ReportEngine.java` | Setup | Team | Report engine interface |
| `src/main/java/edu/itc/salesreport/engine/SalesAggregator.java` | Setup | Team | Aggregator interface |
| `src/main/java/edu/itc/salesreport/engine/FileContent.java` | Setup | Team | Immutable file lines + `POISON` sentinel |
| `src/main/java/edu/itc/salesreport/engine/DataFiles.java` | Setup | Team | Thread-safe file listing, reading, and parsing helpers |
| `src/main/java/edu/itc/salesreport/engine/BranchAccumulator.java` | Setup | Team | Per-branch accumulator (single-thread confined) |
| `src/main/java/edu/itc/salesreport/engine/MonthAggregator.java` | Setup | Team | Monthly aggregator + 3-sigma daily spike detection |
| `src/main/java/edu/itc/salesreport/engine/SequentialReportEngine.java` | Setup | Team | Single-threaded baseline engine |
| `src/main/java/edu/itc/salesreport/ReportMain.java` | Setup | Team | CLI runner printing branch and chain totals |
| `src/main/java/edu/itc/salesreport/FirstThreads.java` | Task 1 | Team | Three named branch worker threads with `start()`/`join()` |
| `src/main/java/edu/itc/salesreport/engine/PoolReportEngine.java` | Task 2 | Team | Fixed thread pool engine (1 task per file, `Future` merge) |
| `src/main/java/edu/itc/salesreport/engine/VirtualThreadReportEngine.java` | Task 3 | Team | Virtual-thread-per-file engine |
| `src/main/java/edu/itc/salesreport/bench/SleepExperiment.java` | Task 3 | Team | 2,000 × 100 ms I/O-bound benchmark |
| `src/main/java/edu/itc/salesreport/engine/ProducerConsumerReportEngine.java` | Task 4 | Team | Bounded `ArrayBlockingQueue` + poison-pill engine |
| `src/main/java/edu/itc/salesreport/bench/SpeedupBenchmark.java` | Task 5 | Team | 1 warm-up + median of 5 runs benchmark across all engines |
| `src/main/java/edu/itc/salesreport/engine/ForkJoinReportEngine.java` | Challenge | Team | `RecursiveTask` divide-and-conquer engine |
| `src/main/java/edu/itc/salesreport/engine/CompletableFutureReportEngine.java` | Challenge | Team | `CompletableFuture.supplyAsync` + `thenCombine` engine |
| `src/test/java/edu/itc/salesreport/engine/SequentialReportEngineTest.java` | Setup | Team | SHA-256 generator, hand-math, and merge tests |
| `src/test/java/edu/itc/salesreport/engine/EngineEqualityTest.java` | Tasks 2–4 | Team | Equality & bad-file tests for Pool, VirtualThread, ProducerConsumer |
| `src/test/java/edu/itc/salesreport/engine/ChallengeEnginesTest.java` | Challenge | Team | Equality & bad-file tests for ForkJoin & CompletableFuture |
| `lab04/first-threads.md` | Task 1 | Team | 3 interleaved runs + `run()` and no-`join()` experiments |
| `lab04/virtual-threads.md` | Task 3 | Team | SleepExperiment medians vs hand math + CPU/carrier explanation |
| `lab04/producer-consumer.md` | Task 4 | Team | One-pill hang experiment + `finally`/backpressure analysis |
| `lab04/speedup.md` | Task 5 | Team | Speed-up table, Amdahl estimate, Mermaid chart, and answers |
| `lab04/adr-001-report-engine.md` | Challenge | Team | ADR recommending `PoolReportEngine` |

---

## 2. Reused Inputs
- **Starter Kit (Lab-04):** `model/`, `ingest/`, `DataFiles`, `BranchAccumulator`, `MonthAggregator`, `SequentialReportEngine`, `ReportMain`.
- **Lab-03 `ui/`:** Preserved untouched at the root.

---

## 3. Change Log

| Date | What Changed | Who |
| :--- | :--- | :--- |
| 2026-12-04 | Implemented Lab-04 Tasks 1–5 and Challenge (`FirstThreads`, `PoolReportEngine`, `VirtualThreadReportEngine`, `SleepExperiment`, `ProducerConsumerReportEngine`, `ForkJoinReportEngine`, `CompletableFutureReportEngine`, `SpeedupBenchmark`), all unit tests, and all `lab04/*.md` reports with real measurements. | Team |
