# Task 1: First Threads (`FirstThreads`)

## 1. Three Runs (with `start()` and `join()`)

All three runs produced `chain revenue 3732255.97` and `same report as the sequential engine: true`.

### Run 1 (533 ms)
```text
worker-REP finished file 10 of 30
worker-BTB finished file 10 of 30
worker-PNH finished file 10 of 30
worker-REP finished file 20 of 30
worker-PNH finished file 20 of 30
worker-BTB finished file 20 of 30
worker-REP finished file 30 of 30
worker-BTB finished file 30 of 30
worker-PNH finished file 30 of 30
chain revenue 3732255.97 in 533 ms
same report as the sequential engine: true
```

### Run 2 (562 ms)
```text
worker-BTB finished file 10 of 30
worker-REP finished file 10 of 30
worker-PNH finished file 10 of 30
worker-BTB finished file 20 of 30
worker-PNH finished file 20 of 30
worker-REP finished file 20 of 30
worker-BTB finished file 30 of 30
worker-REP finished file 30 of 30
worker-PNH finished file 30 of 30
chain revenue 3732255.97 in 562 ms
same report as the sequential engine: true
```

### Run 3 (547 ms)
```text
worker-BTB finished file 10 of 30
worker-REP finished file 10 of 30
worker-PNH finished file 10 of 30
worker-BTB finished file 20 of 30
worker-REP finished file 20 of 30
worker-PNH finished file 20 of 30
worker-BTB finished file 30 of 30
worker-REP finished file 30 of 30
worker-PNH finished file 30 of 30
chain revenue 3732255.97 in 547 ms
same report as the sequential engine: true
```

**Where the order differs (interleaving):** Because the OS scheduler interleaves the three threads concurrently, Run 1 prints `worker-REP` first at file 10 (`REP -> BTB -> PNH`), whereas Runs 2 and 3 print `worker-BTB` first (`BTB -> REP -> PNH`), and at file 20 Run 2 prints `PNH` before `REP` while Run 3 prints `REP` before `PNH`.

---

## 2. Experiment A: Calling `t.run()` Instead of `t.start()`

- **Observed output:** Every line prints `main finished file 10 of 30 ...` (first all 30 files of `BTB`, then `PNH`, then `REP`) and finishes in ~750–900 ms (sequential speed).
- **Explanation:** Calling `t.run()` directly executes the `Runnable` synchronously on the calling `main` thread instead of asking the JVM/OS to spawn a new thread, so no concurrency or interleaving occurs.

---

## 3. Experiment B: Commenting Out the `join()` Loop

- **Observed error:**
```text
Exception in thread "main" java.lang.NullPointerException: Cannot read field "branches" because "other" is null
	at edu.itc.salesreport.engine.MonthAggregator.merge(MonthAggregator.java:36)
	at edu.itc.salesreport.FirstThreads.main(FirstThreads.java:59)
```
- **Explanation:** Without `join()`, `main` immediately enters the merge loop right after starting the worker threads while `results[slot]` is still `null` because the workers have not finished `branchWork(branch)` yet.
