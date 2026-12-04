# Task 3: Virtual Threads & Sleep Experiment

- **Hardware:** 13th Gen Intel(R) Core(TM) i5-13420H (12 logical CPUs)
- **JDK:** OpenJDK 25.0.5 (Temurin), Windows 11 Pro

## 1. `SleepExperiment` Results (2,000 tasks × 100 ms each, median of 5 runs)

| Executor Configuration | Hand Calculation (`tasks ÷ threads × 0.1 s`) | Measured Median |
| :--- | :---: | :---: |
| Platform pool, 100 threads | `2,000 ÷ 100 × 0.1 s = 2,000 ms` (2.0 s) | **2023 ms** |
| Platform pool, 500 threads | `2,000 ÷ 500 × 0.1 s = 400 ms` (0.4 s) | **462 ms** |
| Virtual thread per task | All 2,000 wait concurrently ≈ `100 ms` (0.1 s) | **116 ms** |

---

## 2. Explanation

In `SleepExperiment`, each task is **I/O-bound** (waiting in `Thread.sleep(100)`), so when a virtual thread blocks, the JVM unmounts it from its **carrier** platform thread and lets another virtual thread use that carrier immediately—allowing all 2,000 tasks to wait concurrently in ~116 ms without allocating 2,000 OS threads. By contrast, `ReportMain` is mostly **CPU-bound** (splitting strings, parsing `BigDecimal`s, and updating hash maps). Because CPU-bound virtual threads still execute on a limited pool of **carrier** threads (roughly equal to the 12 logical CPUs), `VirtualThreadReportEngine` cannot compute faster than a platform-thread pool sized to the CPU cores.
