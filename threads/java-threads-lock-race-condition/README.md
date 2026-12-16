## Goal

Educational project showing a **race condition** in plain Java.
Two threads increment a shared counter 10 000 times each, without any lock. The result is usually **less than 20 000** — some increments are lost.

## Classes

| Class               | Responsibility                                                     |
|---------------------|--------------------------------------------------------------------|
| `Main`              | Entry point — submits 2 tasks, waits for them, prints the result   |
| `Counter`           | Shared counter with `count++` — not thread-safe                    |
| `IncrementRunnable` | Calls `counter.increment()` 10 000 times                           |

## Key concepts

| Concept                              | Where     | Why                                                          |
|--------------------------------------|-----------|--------------------------------------------------------------|
| `count++`                            | `Counter` | Not atomic — 3 steps: read, add 1, write                     |
| Shared `Counter` instance            | `Main`    | Both threads change the same field                           |
| `executor.awaitTermination()`        | `Main`    | Waits until both tasks finish before printing the result     |

## Why increments are lost

| Step | Thread 1          | Thread 2          | `count` |
|------|-------------------|-------------------|---------|
| 1    | reads `5`         |                   | 5       |
| 2    |                   | reads `5`         | 5       |
| 3    | writes `5 + 1`    |                   | 6       |
| 4    |                   | writes `5 + 1`    | 6       |

Two increments, but `count` grew by 1 — one update was overwritten.

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

The result differs on every run:

```
Expected: 20000
Actual:   12089
```

Note: sometimes the result is `20000` — e.g. when one thread finishes before the other starts. A race condition does not fail every time, which makes it hard to find.

## Fixes

| Project                            | Fix                     |
|------------------------------------|-------------------------|
| `java-threads-lock-synchronized`   | `synchronized`          |
| `java-threads-lock-atomic`         | `AtomicInteger`         |
| `java-threads-lock-reentrantlock`  | `ReentrantLock`         |

## Project structure

```
java-threads-lock-race-condition/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Counter.java
│   └── IncrementRunnable.java
└── README.md
```
