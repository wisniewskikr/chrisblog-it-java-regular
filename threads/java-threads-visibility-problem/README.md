## Goal

Educational project showing a **visibility problem** in plain Java.
The main thread sets a shared flag `running = false`, but the worker thread may **never see the change** — its loop keeps running.

## Classes

| Class    | Responsibility                                                              |
|----------|-----------------------------------------------------------------------------|
| `Main`   | Entry point — starts the worker, sets the flag after 1 s, checks if it stopped |
| `Worker` | Loops while `running` is `true` — the flag is **not** `volatile`            |

## Key concepts

| Concept                       | Where    | Why                                                                  |
|-------------------------------|----------|----------------------------------------------------------------------|
| Plain `boolean` field         | `Worker` | No guarantee that a write in one thread is seen by another thread    |
| Empty loop body               | `Worker` | `println()` or `sleep()` contain synchronization and could hide the problem |
| `Thread.sleep(1000)`          | `Main`   | Lets the loop run long enough for JIT to optimize it                  |
| `thread.join(3000)`           | `Main`   | Waits at most 3 s instead of forever                                  |
| `setDaemon(true)`             | `Main`   | JVM can exit even though the worker never stops                       |

## Why the worker does not stop

| Cause            | What happens                                                                    |
|------------------|---------------------------------------------------------------------------------|
| CPU cache        | Each thread may read the field from its own core's cache, not from main memory  |
| JIT optimization | JIT sees that the loop never changes `running`, reads it once and turns the loop into `while (true)` |

The Java Memory Model allows both — without `volatile` or synchronization there is no **happens-before** between the write and the read.

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

```
Worker: started
Main:   running = false
Main:   worker still running - it did not see the change
```

Note: the result depends on the JVM and CPU. Sometimes the worker does stop — a visibility problem does not fail every time, which makes it hard to find.

## Fixes

| Project                            | Fix                     |
|------------------------------------|-------------------------|
| `java-threads-visibility-volatile` | `volatile`              |

`synchronized` getters and setters, or `AtomicBoolean`, also fix it.

## Project structure

```
java-threads-visibility-problem/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── Worker.java
└── README.md
```
