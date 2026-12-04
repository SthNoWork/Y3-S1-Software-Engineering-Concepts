# Task 4: `SharedTotalsReportEngine`, `CountDownLatch`, and `Semaphore`

**Hardware:** 13th Gen Intel(R) Core(TM) i5-13420H (8 cores, 12 logical CPUs), OpenJDK 25.0.5

---

## 1. Proving `SharedTotalsReportEngineTest` Catches Missing Synchronization

When `synchronized` is removed from `SharedBranchTotals.add`, `SharedTotalsReportEngineTest.fiftyRunsEqualTheSequentialReport` fails immediately on run 1 with mismatched branch totals and lost receipts/discounts:

```text
[ERROR] SharedTotalsReportEngineTest.fiftyRunsEqualTheSequentialReport:34 branches, run 1 ==>
  expected: <[BranchSummary[branch=BTB, revenue=..., discounts=..., receipts=..., ...
  but was:  <[BranchSummary[branch=BTB, revenue=..., discounts=..., receipts=..., ...
```

With `synchronized` restored on both `add()` and `copy()`, all 50 runs match `SequentialReportEngine` with `peakOpenFiles() <= 4`.

---

## 2. `EngineTiming 2000 8` (180,000 rows, 8 threads, 12 logical CPUs, 1 warm-up + median of 5)

| Engine | Median (ms) | All 5 runs (ms) | Matches Sequential? |
| :--- | :---: | :--- | :---: |
| `SequentialReportEngine` | **141 ms** | `[137, 138, 141, 144, 161]` | `true` |
| `PoolReportEngine` | **45 ms** | `[43, 43, 45, 49, 54]` | `true` |
| `SharedTotalsReportEngine` | **88 ms** | `[84, 87, 88, 90, 93]` | `true` |

- **Peak open files (`SharedTotalsReportEngine`, `Semaphore(4)`):** **4**

---

## 3. Sharing vs. No Sharing

`PoolReportEngine` (45 ms) is nearly twice as fast as `SharedTotalsReportEngine` (88 ms) because each file task writes into its own thread-confined `MonthAggregator` with zero lock contention during parsing, and only merges 90 partial summaries at the end; in `SharedTotalsReportEngine`, all 8 worker threads contend on the same 3 `SharedBranchTotals` locks on every single transaction row (180,000 lock acquisitions) and are also throttled to 4 concurrent file reads by `Semaphore(4)`. You would still choose a shared, locked total when memory is too constrained to hold per-task partial maps/accumulators, or when callers need to observe live running progress/totals while tasks are still executing.
