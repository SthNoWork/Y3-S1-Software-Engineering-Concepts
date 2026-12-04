# Tasks 2 & 3: Fixing Lost Updates (`synchronized` vs. Atomics)

**Hardware:** 13th Gen Intel(R) Core(TM) i5-13420H (8 cores, 12 logical CPUs), OpenJDK 25.0.5

---

## 1. Task 2 Experiments (`SynchronizedRunningTotals`)

- **Baseline `sync 20 8 50`:** `0` wrong out of 20 (`lowest rows 4500 of 4500`). `RunningTotalsTest` passes (`50` runs, `0` wrong).
- **Experiment 1 (Wrong lock — `synchronized (new Object())`):** Fails ~20 out of 20 runs. Every thread allocates a brand-new `Object` monitor on every `add()` call, so two threads never contend on the same lock and still interleave on `rows`, `revenue`, and `byCategory`.
- **Experiment 2 (`volatile` on `rows` and `revenue` without locks):** Fails ~20 out of 20 runs. `volatile` guarantees visibility of each individual read and write across threads, but `rows++` and `revenue = revenue.add(r)` are still compound read-modify-write operations that interleave and lose updates.
- **Why `t.revenue()` is computed before `synchronized (this)`:** `SaleTransaction` is immutable and `t.revenue()` touches no shared fields, so computing it outside the critical section shrinks the time each thread holds the lock and reduces lock contention.

---

## 2. Task 3 (`AtomicRunningTotals`) — The `getOrDefault + put` Trap

- **Observed bug before `merge()`:** `rows` (`LongAdder`) and `revenue` (`AtomicReference.accumulateAndGet`) matched the baseline, **but `byCategory` failed** (20 wrong out of 20 runs).
- **Why:** Even though `ConcurrentHashMap` makes `getOrDefault` and `put` individually thread-safe, calling them as two separate steps is a **check-then-act** race: two threads can read the same old category total, add their own `r`, and one `put` overwrites the other. Replacing both calls with a single atomic `byCategory.merge(t.category(), r, BigDecimal::add)` fixes it (`0` wrong out of 20).

---

## 3. `TotalsTiming 2000` (180,000 rows, 12 logical CPUs, 1 warm-up + median of 5)

| Impl | Threads | Median (ms) | All 5 runs (ms) |
| :--- | :---: | :---: | :--- |
| `sync` | 1 | **14** | `[11, 14, 14, 16, 22]` |
| `sync` | 2 | **29** | `[19, 22, 29, 29, 34]` |
| `sync` | 4 | **27** | `[24, 26, 27, 31, 31]` |
| `sync` | 8 | **26** | `[23, 24, 26, 27, 28]` |
| `atomic` | 1 | **13** | `[12, 12, 13, 14, 19]` |
| `atomic` | 2 | **22** | `[18, 20, 22, 22, 29]` |
| `atomic` | 4 | **25** | `[24, 24, 25, 26, 27]` |
| `atomic` | 8 | **31** | `[30, 30, 31, 32, 34]` |

- **Why more threads do not make these totals faster:** One thread is fastest (`13–14 ms`) because every single row updates the exact same few shared variables (`rows`, `revenue`, and 6 category keys). With 2–8 threads, high **contention** forces threads to serialize on the `this` monitor (`sync`) or repeatedly fail and retry `AtomicReference` CAS loops (`atomic`), making multi-threaded updates slower than running uncontended on 1 thread.
