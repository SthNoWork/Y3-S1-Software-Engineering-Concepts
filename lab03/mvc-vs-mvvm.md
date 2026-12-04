# MVC (Lab-02) vs. MVVM (Lab-03) Comparison

## 1. Quantitative Comparison

| Metric | MVC (Lab-02) | MVVM (Lab-03) | How Measured |
| :--- | :--- | :--- | :--- |
| **Lines of presentation code** | 56 (`ReportController`) + 151 (`fx/ReportView`) = **207** | 269 (`ReportViewModel`) + 131 (`ReportView`) + 163 (ports, commands, jobs) = **563** (+44 `DashboardView`) | Line count (`\n`) |
| **Presentation-logic line coverage without toolkit** | `ReportController` tested (`ReportControllerTest`), `fx/ReportView` 0% without toolkit | **98.3%** (`115 of 117` lines in `ReportViewModel`; `137 of 139` = **98.6%** including `JobListener` & `LoadResult`) | JaCoCo 0.8.15 (`target/site/jacoco/jacoco.csv`) |
| **`javafx.scene` imports in logic class** | 0 in `ReportController`, **11** in `fx/ReportView` | **0** in `ReportViewModel` (`javafx.base` only, guarded by `ViewModelImportsTest`) | Import inspection |
| **Control types referenced by logic class** | 0 in `ReportController` (via `ErrorDisplay`); `fx/ReportView` binds directly | **0** in `ReportViewModel` | Code inspection |
| **Test run time of presentation logic** | Headless controller only | **0.239 s** for 16 tests in `ReportViewModelTest` (plus 0.005 s for `ViewModelImportsTest`) without starting JavaFX | Surefire XML report |
| **UI frozen during a load** | **Yes** (worst gap **1,615 ms** on `CallerThreadJobs`) | **No** (worst gap **70 ms** with `FxBackgroundJobs`) | `LoadBenchmarkApp` (Task 4) |

---

## 2. Architectural Evaluation & Conclusion

Moving from Lab-02 MVC to Lab-03 MVVM significantly improved testability, concurrency safety, and multi-view reuse. All validation rules, command enablement (`canGenerate`, `cancelCommand`), currency formatting, and async state transitions now live in `ReportViewModel` and are verified by 16 deterministic JUnit tests in 0.239 s (98.3% line coverage) without initializing the JavaFX toolkit. Binding `DashboardView` to the exact same `ReportViewModel` instance required zero changes to the ViewModel itself, proving clean separation between presentation state and widget layout. On the downside, MVVM introduces more classes and interfaces (`Command`, `DelegateCommand`, `SummarySource`, `BackgroundJobs`, `ManualJobs`) and makes binding chains harder to debug when a dependency is omitted from `Bindings.createStringBinding`. For small, synchronous CRUD screens or server-rendered pages (such as `sales-web` with Spring MVC), traditional MVC remains simpler with less ceremony; for rich interactive desktop clients with live validation, background tasks, and synchronized multiple windows, MVVM is clearly worth the extra structure.
