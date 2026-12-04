# Task 4: Producer-Consumer with Bounded Queue & Poison Pills

## 1. One-Pill Experiment (Putting Only 1 `POISON` Instead of `consumers` Pills)

- **Behavior:** With 1 consumer (`producerConsumerEqualsSequential(1)`), the test passes because the single consumer receives the single pill and exits. With 2, 4, or 8 consumers (`[2]`, `[3]`, `[4]`) and `producerConsumerFailsOnABadFileInsteadOfHanging` (4 consumers), only **one** consumer receives `FileContent.POISON` and terminates, while the remaining `consumers - 1` threads block forever inside `queue.take()`.
- **Result:** All 4 multi-consumer tests fail after **20 seconds** each (80+ seconds total) with `@Timeout` `TimeoutException` (`timed out after 20 seconds`), because `pool.close()` waits for every consumer task to finish.

---

## 2. Design Rationale

Putting one `FileContent.POISON` per consumer inside a `finally` block guarantees that even if `DataFiles.read(file)` throws an `IOException` on a malformed file, every consumer thread still receives a termination pill, exits `consume()`, and allows `generate()` to propagate the `ExecutionException` instead of deadlocking inside `try (ExecutorService pool = ...)`. Meanwhile, the bounded capacity (`ArrayBlockingQueue<>(capacity)`) applies backpressure to the producer: if the producer reads files faster than consumers can parse them, `queue.put(content)` blocks, preventing unbounded memory growth (`OutOfMemoryError`) when processing large datasets.
