# Performance & Responsiveness Measurements

## 1. Environment & Methodology

- **Hardware:** 13th Gen Intel(R) Core(TM) i5-13420H (12 threads), 16 GB RAM
- **OS & Runtime:** Windows 11 Pro (10.0.26300), OpenJDK 25.0.5 (Temurin), JavaFX 25.0.4, Apache Maven 3.10.1
- **Harness:** `edu.itc.salesreport.ui.LoadBenchmarkApp` paired with `FrameGapMonitor` (`javafx.animation.AnimationTimer`)
- **Dataset:** August 2026 (`2026-08`), 3 branches (`PNH`, `REP`, `BTB`), 31 days/branch, 5,000 rows/day, seed 42 (93 CSV files, 465,000 rows)
- **Command:** `mvn -q javafx:run "-Dapp.main=edu.itc.salesreport.ui.LoadBenchmarkApp" "-Djavafx.args=--data=data --month=2026-08"`
- **Sampling:** 2 warm-up runs followed by 5 measured runs per execution mode (`CallerThreadJobs` vs `FxBackgroundJobs` backed by virtual threads)

---

## 2. Benchmark Results (2 Warm-up + 5 Measured Runs)

| Mode | Run | Load Time (ms) | Max Frame Gap (ms) |
| :--- | :---: | :---: | :---: |
| `caller-thread` | 1 | 1634 | 0 |
| `caller-thread` | 2 | 1405 | 1615 |
| `caller-thread` | 3 | 1303 | 1505 |
| `caller-thread` | 4 | 1342 | 1489 |
| `caller-thread` | 5 | 1186 | 1344 |
| **caller-thread Summary** | **Mean / Worst** | **1374 ms** | **1615 ms** |
| `fx-task` | 1 | 1229 | 70 |
| `fx-task` | 2 | 1222 | 64 |
| `fx-task` | 3 | 1211 | 64 |
| `fx-task` | 4 | 1209 | 65 |
| `fx-task` | 5 | 1204 | 62 |
| **fx-task Summary** | **Mean / Worst** | **1215 ms** | **70 ms** |

---

## 3. Manual Responsiveness Observation

When running with `CallerThreadJobs`, clicking **Generate** blocks the JavaFX Application Thread for the entire CSV read and aggregation duration (~1.2–1.6 seconds on 465,000 rows, producing up to a 1,615 ms frame gap), causing window dragging, text entry in the `productFilter` field, and clicks on **Cancel** to freeze completely until loading finishes. With `FxBackgroundJobs`, all CSV parsing and aggregation execute inside a `javafx.concurrent.Task` on a virtual worker thread while `AnimationTimer` pulses continue smoothly (worst frame gap 70 ms, well under the 100 ms threshold). Total load time remains comparable (mean 1,215 ms vs. 1,374 ms) while the UI stays responsive, the `ProgressBar` advances per branch, and **Cancel** aborts remaining branch loads while preserving previously loaded summaries.
