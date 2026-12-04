# Challenge: `BoundedBuffer` (`wait`/`notifyAll`) & `ConditionBuffer` (`ReentrantLock`)

1. **Why `while` and not `if` around `wait()` / `await()`:**
   Threads can experience spurious wakeups, or another thread can consume/fill the last slot between the time a thread is notified and the time it re-acquires the lock. Using `while` re-checks the condition (`items.size() == capacity` or `items.isEmpty()`) after waking up and goes back to waiting if the condition is still not met.

2. **Why `notifyAll()` and not `notify()` in `BoundedBuffer`:**
   `BoundedBuffer` uses a single intrinsic monitor wait set for both waiting producers (buffer full) and waiting consumers (buffer empty). Calling `notify()` wakes only one arbitrary thread—if a consumer calls `notify()` and happens to wake another waiting consumer while the buffer is empty, that consumer goes back to waiting and all threads can stall permanently; `notifyAll()` wakes all waiters so at least one producer can proceed.

3. **Why `signal()` is enough in `ConditionBuffer`:**
   `ConditionBuffer` separates waiting producers and waiting consumers onto two distinct `Condition` queues (`notFull` and `notEmpty`). When `put()` adds an item, `notEmpty.signal()` is guaranteed to wake a waiting **consumer**, and when `take()` removes an item, `notFull.signal()` is guaranteed to wake a waiting **producer**, avoiding wasted wakeups.
