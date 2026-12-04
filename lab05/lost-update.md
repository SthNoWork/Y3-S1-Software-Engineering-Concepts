# Task 1: See the Lost Update (`LostUpdateExperiment`)

**Hardware:** 13th Gen Intel(R) Core(TM) i5-13420H (8 cores, 12 logical CPUs), OpenJDK 25.0.5

---

## 1. Observed Runs (`unsafe`, 20 runs each)

| Threads | Rows per file | Wrong runs (out of 20) | Lowest rows seen | Expected rows |
| :---: | :---: | :---: | :---: | :---: |
| 1 | 50 | **0** | 4500 | 4500 |
| 2 | 50 | **20** | 3464 | 4500 |
| 8 | 50 | **20** | 2116 | 4500 |
| 8 | 500 | **20** | 11082 | 45000 |

---

## 2. How `rows++` Loses an Update (Timeline)

| `T1` | `T2` |
| :--- | :--- |
| Reads `rows` (`41`) into register | |
| | Reads `rows` (`41`) into register |
| Adds `1` (`41 + 1 = 42`) | |
| Writes `rows = 42` | |
| | Adds `1` (`41 + 1 = 42`) |
| | Writes `rows = 42` |

Two transactions were processed, yet `rows` only increased from `41` to `42`.

---

## 3. Explanation

With one thread, every `read-modify-write` sequence (`rows++`, `revenue = revenue.add(r)`, and `byCategory.getOrDefault/put`) finishes completely before the next transaction starts, so no intermediate values are overwritten. With two or more threads running concurrently, more threads overlap inside those unprotected read-modify-write windows at the same time, causing more stale reads and overwriting each other's updates.
