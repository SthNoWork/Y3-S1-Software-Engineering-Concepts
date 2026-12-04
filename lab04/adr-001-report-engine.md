# ADR-001: Selection of Multithreaded Report Engine

## Status
Accepted

## Context
Head office needs a concurrent `ReportEngine` implementation for the Angkor Mart monthly sales reporting pipeline (scaling from 450,000 rows in Lab-04 toward ~1,000,000 rows in Lab-08) on a 12-logical-CPU Windows 11 workstation (JDK 25). Every concurrent engine must produce a `MonthlyReport` strictly equal to `SequentialReportEngine`, fail cleanly on malformed headers (`IOException`), and be easy to read, test, and maintain.

## Options Measured (450,000 rows, 1 warm-up + median of 5 runs)
1. **`PoolReportEngine(8)`:** 111 ms (3.3× speed-up) — fixed thread pool, one `Callable` task per file, `Future.get()` + sequential merge in `main`.
2. **`VirtualThreadReportEngine`:** 115 ms (3.2× speed-up) — same structure using virtual threads.
3. **`ProducerConsumerReportEngine(4, 8)`:** 121 ms (3.0× speed-up) — single producer thread + `ArrayBlockingQueue` + poison pills.
4. **`ForkJoinReportEngine`:** 121 ms (3.0× speed-up) — `RecursiveTask<MonthAggregator>` splitting the 90-file list in halves.
5. **`CompletableFutureReportEngine(8)`:** 105 ms (3.5× speed-up) — `supplyAsync` + sequential `thenCombine` chain.

## Decision
Select **`PoolReportEngine`** (from Task 2) as the production report engine for Labs 05–08.

## Consequences
- **Speed:** Delivers near-peak throughput (111 ms vs. 105 ms for `CompletableFuture`, within normal ~5–10% run variance) and 3.3× faster than sequential (367 ms).
- **Readability & Testability:** Much simpler control flow than recursive `ForkJoinTask` or `CompletableFuture` `CompletionException`/`UncheckedIOException` unwrapping; easily verified across thread counts (1, 2, 4, 8) in `EngineEqualityTest`.
- **Error Handling:** `ExecutionException` directly wraps the failing file's `IOException`, and `try (ExecutorService pool = ...)` guarantees clean shutdown without needing poison pills.
