# Guarded-By Inventory (Lab-05)

| Class | Field | Guard | Why |
| :--- | :--- | :--- | :--- |
| `SynchronizedRunningTotals` | `rows`, `revenue`, `byCategory` | Lock of `this` | All three change together atomically inside `add()` and are read under `this` |
| `AtomicRunningTotals` | `rows` | `LongAdder` (atomic) | High-throughput counter updated by every row without a lock |
| `AtomicRunningTotals` | `revenue` | `AtomicReference` (CAS via `accumulateAndGet`) | Lock-free atomic BigDecimal updates across threads |
| `AtomicRunningTotals` | `byCategory` | `ConcurrentHashMap` + atomic `merge()` | Thread-safe per-key accumulation without check-then-act races |
| `SharedBranchTotals` | `acc` | Lock of `this` | `BranchAccumulator` is not thread-safe; `add()` and `copy()` synchronize on `this` |
| `SharedTotalsReportEngine` | `openFiles` | `Semaphore(maxOpenFiles)` | Limits concurrent file reads to at most `maxOpenFiles` permits |
| `SharedTotalsReportEngine` | `open`, `peakOpen` | `AtomicInteger` | Lock-free tracking of current and peak concurrent open files |
| `SharedTotalsReportEngine` | `branches` (local) | `ConcurrentHashMap` + `computeIfAbsent` | Creates each branch's `SharedBranchTotals` instance atomically once |
| `SharedTotalsReportEngine` | `invalidRows` (local) | `ConcurrentLinkedQueue` | Lock-free thread-safe collection of anomaly strings from all worker tasks |
| `BranchLedger` | `revenue` | Lock of `this` (plus caller global lock order in `RevenueCorrections.move`) | `revenue()` and `add()` synchronize on `this`; multi-ledger transfers lock smaller `branch` first |
| `BoundedBuffer` | `items` | Lock of `this` | `put()` and `take()` mutate `ArrayDeque` and coordinate via `wait()`/`notifyAll()` under `this` |
| `ConditionBuffer` | `items` | `ReentrantLock lock` | `put()` and `take()` mutate `ArrayDeque` and await/signal `notFull`/`notEmpty` under `lock` |
