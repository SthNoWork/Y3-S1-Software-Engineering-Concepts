# Task 5: Deadlock Analysis & Global Lock Order Fix

## 1. Deadlock Excerpt from `lab05/deadlock-dump.txt` (`jcmd 2440 Thread.print`)

```text
Found one Java-level deadlock:
=============================
"clerk-PNH-to-REP":
  waiting to lock monitor 0x0000026ce0935220 (object 0x0000000715546660, a edu.itc.salesreport.engine.BranchLedger),
  which is held by "clerk-REP-to-PNH"

"clerk-REP-to-PNH":
  waiting to lock monitor 0x0000026ce0934860 (object 0x000000071561f490, a edu.itc.salesreport.engine.BranchLedger),
  which is held by "clerk-PNH-to-REP"

Java stack information for the threads listed above:
===================================================
"clerk-PNH-to-REP":
	at edu.itc.salesreport.engine.RevenueCorrections.moveBroken(RevenueCorrections.java:16)
	- waiting to lock <0x0000000715546660> (a edu.itc.salesreport.engine.BranchLedger)
	- locked <0x000000071561f490> (a edu.itc.salesreport.engine.BranchLedger)
...
"clerk-REP-to-PNH":
	at edu.itc.salesreport.engine.RevenueCorrections.moveBroken(RevenueCorrections.java:16)
	- waiting to lock <0x000000071561f490> (a edu.itc.salesreport.engine.BranchLedger)
	- locked <0x0000000715546660> (a edu.itc.salesreport.engine.BranchLedger)
```

---

## 2. Per-Thread Lock Analysis

| Thread | State | Holds Lock | Waits For Lock | Source Line |
| :--- | :--- | :--- | :--- | :--- |
| `clerk-PNH-to-REP` | `BLOCKED (on object monitor)` | `<0x000000071561f490>` (`PNH` `BranchLedger`) | `<0x0000000715546660>` (`REP` `BranchLedger`) | `RevenueCorrections.java:16` |
| `clerk-REP-to-PNH` | `BLOCKED (on object monitor)` | `<0x0000000715546660>` (`REP` `BranchLedger`) | `<0x000000071561f490>` (`PNH` `BranchLedger`) | `RevenueCorrections.java:16` |

---

## 3. Global Lock Order Fix

In `RevenueCorrections.move(from, to, amount)`, both threads compare `from.branch().compareTo(to.branch())` and always acquire the alphabetically smaller branch (`PNH`) first and the larger branch (`REP`) second. Because every thread acquires locks in the exact same global order, a circular wait is impossible (`DeadlockDemo fixed` finishes with `done: PNH 1000.00, REP 1000.00, sum 2000.00`, and `RevenueCorrectionsTest` passes).
