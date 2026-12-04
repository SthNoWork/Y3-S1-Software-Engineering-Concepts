# Task 5: Speed-Up Table & Amdahl's Law

- **Hardware:** 13th Gen Intel(R) Core(TM) i5-13420H (8 cores / 12 logical CPUs), 16 GB RAM
- **OS & JDK:** Windows 11 Pro (10.0.26300), OpenJDK `25.0.5.1+2-LTS`
- **Dataset:** September 2026 (`2026-09`), 90 files, 450,000 rows (`SalesDataGenerator` seed `42`)
- **Method:** 1 warm-up run followed by the median of 5 measured runs per engine (`SpeedupBenchmark`), verifying `report.equals(expected)` after every run.

---

## 1. Measured Results

| Engine | Median (ms) | Speed-up |
|---|---:|---:|
| sequential | 367 | 1.0 |
| pool, 1 thread | 329 | 1.1 |
| pool, 2 threads | 172 | 2.1 |
| pool, 4 threads | 113 | 3.2 |
| pool, 8 threads | 111 | 3.3 |
| pool, 12 threads (= cores) | 112 | 3.3 |
| virtual threads | 115 | 3.2 |
| producer-consumer, 4 consumers | 121 | 3.0 |
| fork/join (challenge) | 121 | 3.0 |
| CompletableFuture (challenge) | 105 | 3.5 |

---

## 2. Amdahl's Law Estimate

Using the 4-thread pool speed-up $S(4) = 3.2$:

$$s = \frac{\frac{4}{S(4)} - 1}{3} = \frac{\frac{4}{3.2} - 1}{3} = \frac{1.25 - 1}{3} = \frac{0.25}{3} \approx 0.083 \text{ (8.3\% serial)}$$

Predicted speed-up for 8 threads:

$$S(8) = \frac{1}{s + \frac{1 - s}{8}} = \frac{1}{0.083 + \frac{0.917}{8}} = \frac{1}{0.083 + 0.115} \approx 5.05$$

- **Comparison:** Predicted $S(8) \approx 5.1$ vs. measured $S(8) = 3.3$. Measured speed-up plateaus around 3.3× rather than reaching 5.1× because of hybrid P/E-core CPU scheduling, shared L3 cache / memory-bus bandwidth saturation, GC pauses from parsing 450,000 `BigDecimal` rows, and the serial merge in `main`.

---

## 3. Pool Engine Speed-Up Chart

```mermaid
xychart-beta
  title "PoolReportEngine speed-up"
  x-axis "threads" [1, 2, 4, 8]
  y-axis "speed-up" 0 --> 5
  bar [1.1, 2.1, 3.2, 3.3]
```

---

## 4. Analysis

- **(a) Fastest engine & noise:** `CompletableFutureReportEngine(8)` (105 ms, 3.5×) and `PoolReportEngine(8)` (111 ms, 3.3×) were fastest; the 6 ms gap (~5%) is within typical ±10% laptop run-to-run variance, so both are effectively tied at the top.
- **(b) Why speed-up stops growing:** Once threads saturate the CPU memory bus, file I/O, and GC bandwidth, adding more threads (8 → 12) yields no extra throughput while the serial merge and `toReport` phase remain fixed.
- **(c) Which engine to keep for Lab-08:** Keep `PoolReportEngine` (sized to `Runtime.getRuntime().availableProcessors()` or 8 threads) because it achieves top speed (~111 ms) with simple, readable `ExecutorService` + `Future` code and clean exception propagation.
