## Goal

Educational project showing how to fix a **visibility problem** with `volatile` in plain Java.
The main thread sets a shared flag `running = false`. The flag is `volatile`, so the worker thread always sees the change and **stops**.

## Classes

| Class    | Responsibility                                                              |
|----------|-----------------------------------------------------------------------------|
| `Main`   | Entry point — starts the worker, sets the flag after 1 s, checks if it stopped |
| `Worker` | Loops while `running` is `true` — the flag is `volatile`                    |

## Key concepts

| Concept                       | Where    | Why                                                                  |
|-------------------------------|----------|----------------------------------------------------------------------|
| `volatile boolean` field      | `Worker` | Every read sees the latest write made by any thread                  |
| Happens-before                | `Worker` | A write to a `volatile` field happens-before every later read of it   |
| `thread.join(3000)`           | `Main`   | Waits at most 3 s — here the worker stops right away                  |

## What volatile does

| Without `volatile`                                  | With `volatile`                                     |
|-----------------------------------------------------|-----------------------------------------------------|
| A thread may read a stale value from cache          | Every read gets the current value                   |
| A write may stay in the writing thread's cache      | Every write is visible to other threads at once     |
| JIT may read the field once and reuse the value     | JIT must read the field every time                  |
| Instructions around the field may be reordered      | Reordering across the field is not allowed          |

## What volatile does not do

`volatile` gives **visibility**, not **atomicity**. `count++` on a `volatile` field still loses increments (read, add 1, write — 3 steps).

| Mechanism                        | Visibility | Atomicity                          | Lock |
|----------------------------------|------------|------------------------------------|------|
| `volatile`                       | Yes        | No — only a single read or write   | No   |
| `AtomicInteger` / `AtomicBoolean`| Yes        | Yes — CAS                          | No   |
| `synchronized` / `ReentrantLock` | Yes        | Yes                                | Yes  |

## When to use

| Good fit                                         | Poor fit                                            |
|--------------------------------------------------|-----------------------------------------------------|
| Stop / start flag (`running`, `shutdown`)        | Counters (`count++`)                                |
| One thread writes, many threads read             | Many threads write based on the previous value      |
| Publishing a ready object (double-checked locking) | Several fields that must change together          |

Rule: `volatile` means "everyone sees the current value", not "only one thread changes it at a time".

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

The number of iterations differs on every run:

```
Worker: started
Main:   running = false
Worker: stopped after 1954311966 iterations
Main:   worker stopped
```

## Related projects

| Project                            | Difference                                        |
|------------------------------------|---------------------------------------------------|
| `java-threads-visibility-problem`  | Same flag without `volatile` — worker may never stop |
| `java-threads-lock-atomic`         | `AtomicInteger` — visibility and atomicity        |
| `java-threads-lock-race-condition` | Atomicity problem — `volatile` would not fix it   |

## Project structure

```
java-threads-visibility-volatile/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── Worker.java
└── README.md
```
