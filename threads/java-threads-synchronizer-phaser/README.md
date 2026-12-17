## Goal

Educational project showing `Phaser` in plain Java — a reusable barrier where the number of parties **can change**.
A group of hikers walks 3 stages. Nobody starts the next stage until all have finished the current one.
`hiker-3` **leaves** after stage 1, `hiker-4` **joins** at stage 2.

## Classes

| Class           | Responsibility                                                                   |
|-----------------|----------------------------------------------------------------------------------|
| `Main`          | Entry point — the guide: registers hikers, holds stage 2 open for `hiker-4`, then leaves |
| `TripPhaser`    | `Phaser` with `onAdvance()` — prints the end of each stage, terminates after stage 3 |
| `HikerRunnable` | Walks stages until the phaser terminates; may leave after a given stage          |
| `Log`           | Prints time since start and thread name                                          |

## Key concepts

| Concept                    | Where           | Why                                                              |
|----------------------------|-----------------|------------------------------------------------------------------|
| `register()`               | `Main`          | Adds a party — before the thread starts                          |
| `arriveAndAwaitAdvance()`  | `HikerRunnable` | Arrives and waits for the others (like `CyclicBarrier.await()`)  |
| `arriveAndDeregister()`    | `HikerRunnable`, `Main` | Arrives one last time and stops counting — does not wait |
| `getPhase()`               | `HikerRunnable` | Current phase number, from 0 — a new party knows where it joined |
| `onAdvance()`              | `TripPhaser`    | Runs once per phase; returns `true` to terminate the phaser      |
| `isTerminated()`           | `HikerRunnable` | Ends the loop after the last stage                               |
| Main thread as a party     | `Main`          | Stage 2 cannot finish before the guide arrives — safe moment to add `hiker-4` |

## How it works

| Stage | Parties                                    | What happens                                      |
|-------|--------------------------------------------|---------------------------------------------------|
| 1     | guide, hiker-1, hiker-2, hiker-3           | hiker-3 arrives and deregisters → 3 parties left  |
| 2     | guide, hiker-1, hiker-2, + hiker-4         | guide adds hiker-4, then deregisters → 3 parties left |
| 3     | hiker-1, hiker-2, hiker-4                  | `onAdvance()` returns `true` → phaser terminated  |

## CyclicBarrier vs Phaser

| Feature                | `CyclicBarrier`                     | `Phaser`                                        |
|------------------------|-------------------------------------|-------------------------------------------------|
| Number of parties      | Fixed in the constructor            | Changes — `register()`, `arriveAndDeregister()` |
| Arrive without waiting | No                                  | Yes — `arrive()`, `arriveAndDeregister()`       |
| Action at end of phase | Barrier action (`Runnable`)         | `onAdvance()` — can also stop the phaser        |
| Phase number           | No                                  | Yes — `getPhase()`                              |
| Thread interrupted     | Barrier broken for all              | Others keep going                               |

`Phaser` can also replace `CountDownLatch`: workers call `arrive()`, the main thread calls `awaitAdvance(0)`.

## Things to know

- Register **before** starting the thread — otherwise the phase may advance without it
- To add a party safely mid-phase, some party must still be unarrived (here: the guide)
- `onAdvance()` runs in the last arriving thread — keep it short
- More than 65 535 parties — use a tree of phasers (`new Phaser(parent)`)

## Requirements

* Java 21 (works with Java 7+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Times differ slightly on every run:

```
[   0 ms] hiker-2: walks stage 1
[   0 ms] hiker-1: walks stage 1
[   0 ms] hiker-3: walks stage 1
[ 337 ms] hiker-1: reached the end of stage 1
[ 430 ms] hiker-3: reached the end of stage 1
[ 430 ms] hiker-3: leaves the group
[ 539 ms] hiker-2: reached the end of stage 1
[ 547 ms] hiker-2: === stage 1 finished, parties left: 3 ===
[ 547 ms] hiker-2: walks stage 2
[ 547 ms] main: hiker-4 joins the group
[ 547 ms] hiker-1: walks stage 2
[ 549 ms] hiker-4: walks stage 2
[ 758 ms] hiker-4: reached the end of stage 2
[ 854 ms] hiker-1: reached the end of stage 2
[1056 ms] hiker-2: reached the end of stage 2
[1069 ms] hiker-2: === stage 2 finished, parties left: 3 ===
[1070 ms] hiker-2: walks stage 3
[1070 ms] hiker-1: walks stage 3
[1070 ms] hiker-4: walks stage 3
[1277 ms] hiker-4: reached the end of stage 3
[1371 ms] hiker-1: reached the end of stage 3
[1578 ms] hiker-2: reached the end of stage 3
[1578 ms] hiker-2: === stage 3 finished, parties left: 3 ===
[1580 ms] main: trip finished, phaser terminated: true
```

## Related projects

| Project                                    | Difference                                  |
|--------------------------------------------|---------------------------------------------|
| `java-threads-synchronizer-cyclicbarrier`  | Fixed number of parties                     |
| `java-threads-synchronizer-countdownlatch` | One-time; main thread waits for workers     |

## Project structure

```
java-threads-synchronizer-phaser/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── TripPhaser.java
│   ├── HikerRunnable.java
│   └── Log.java
└── README.md
```
