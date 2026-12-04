# Lab-05: Threads Communication and Synchronization

**Branch:** `lab-05` · **Tag:** `lab-05`  
**Pull Request:** `Lab-05 – <Team Name>`

---

## 1. Files Added / Updated in Lab-05

| Path | Task | Purpose |
| :--- | :--- | :--- |
| `src/main/java/edu/itc/salesreport/engine/MonthFiles.java` | Setup | Shared file listing and line-reading helpers |
| `src/main/java/edu/itc/salesreport/engine/ReportAssembler.java` | Setup | Converts branch accumulators into `MonthlyReport` |
| `src/main/java/edu/itc/salesreport/engine/RunningTotals.java` | Task 1 | Shared chain-totals contract |
| `src/main/java/edu/itc/salesreport/engine/UnsafeRunningTotals.java` | Task 1 | Unsynchronized baseline demonstrating lost updates |
| `src/main/java/edu/itc/salesreport/engine/LostUpdateExperiment.java` | Tasks 1–3 | Multi-threaded runner counting wrong totals against 1-thread baseline |
| `src/main/java/edu/itc/salesreport/engine/SynchronizedRunningTotals.java` | Task 2 | Thread-safe totals guarded by `this` |
| `src/main/java/edu/itc/salesreport/engine/AtomicRunningTotals.java` | Task 3 | Lock-free totals using `LongAdder`, `AtomicReference`, `ConcurrentHashMap.merge` |
| `src/main/java/edu/itc/salesreport/engine/TotalsTiming.java` | Task 3 | Median-of-5 timing harness for `sync` vs `atomic` |
| `src/main/java/edu/itc/salesreport/engine/SharedBranchTotals.java` | Task 4 | Synchronized wrapper around `BranchAccumulator` |
| `src/main/java/edu/itc/salesreport/engine/SharedTotalsReportEngine.java` | Task 4 | Shared-totals engine using `CountDownLatch` and `Semaphore` |
| `src/main/java/edu/itc/salesreport/engine/EngineTiming.java` | Task 4 | Median-of-5 timing harness comparing `Sequential`, `Pool`, and `SharedTotals` |
| `src/main/java/edu/itc/salesreport/engine/BranchLedger.java` | Task 5 | Synchronized per-branch ledger for transfers |
| `src/main/java/edu/itc/salesreport/engine/RevenueCorrections.java` | Task 5 | `moveBroken` (deadlocks) and `move` (global lock order) |
| `src/main/java/edu/itc/salesreport/engine/DeadlockDemo.java` | Task 5 | Reproduces deadlock (`broken`) and verifies fix (`fixed`) |
| `src/main/java/edu/itc/salesreport/engine/BoundedBuffer.java` | Challenge | Blocking queue using `wait()`/`notifyAll()` |
| `src/main/java/edu/itc/salesreport/engine/ConditionBuffer.java` | Challenge | Blocking queue using `ReentrantLock` + `notFull`/`notEmpty` `Condition`s |
| `src/test/java/edu/itc/salesreport/engine/RunningTotalsTest.java` | Tasks 2–3 | 50-run concurrency tests for `sync` and `atomic` |
| `src/test/java/edu/itc/salesreport/engine/SharedTotalsReportEngineTest.java` | Task 4 | 50-run stress test + `peakOpenFiles <= 4` + Lab-04 `PoolReportEngine` parity |
| `src/test/java/edu/itc/salesreport/engine/RevenueCorrectionsTest.java` | Task 5 | Preemptive timeout test verifying deadlock-free transfers |
| `src/test/java/edu/itc/salesreport/engine/BoundedBufferTest.java` | Challenge | 4-producer/4-consumer tests for `BoundedBuffer`, `ConditionBuffer`, and `ProducerConsumer` |
| `lab05/lost-update.md` | Task 1 | Observed lost-update runs, `T1 | T2` timeline, and explanation |
| `lab05/fixes.md` | Tasks 2–3 | Wrong-lock/volatile/`get+put` experiments + `TotalsTiming` table |
| `lab05/engine.md` | Task 4 | Missing-lock failure output, `EngineTiming` table, sharing analysis |
| `lab05/deadlock-dump.txt` | Task 5 | `jcmd <pid> Thread.print` deadlock dump |
| `lab05/deadlock.md` | Task 5 | Deadlock lock-holder/waiter analysis and global lock-order fix |
| `lab05/guarded-by.md` | Task 5 | Guard documentation for every shared mutable field |
| `lab05/challenge.md` | Challenge | Answers on `while`, `notifyAll()`, and `Condition.signal()` |

---

## 2. Reused Inputs from Earlier Labs
- `model/`, `ingest/`, `BranchAccumulator`, `SequentialReportEngine`, and `PoolReportEngine` from Lab-04.

---

## 3. Change Log

| Date | What Changed | Who |
| :--- | :--- | :--- |
| 2026-12-04 | Implemented Lab-05 Tasks 1–5 and Challenge (`RunningTotals`, `SynchronizedRunningTotals`, `AtomicRunningTotals`, `SharedBranchTotals`, `SharedTotalsReportEngine`, `RevenueCorrections`, `BoundedBuffer`, `ConditionBuffer`), all tests, `jcmd` deadlock dump, and `lab05/*.md` reports. | Team |
