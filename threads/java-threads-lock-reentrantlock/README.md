## Goal

Educational project showing how to fix a **race condition** with `ReentrantLock` in plain Java.
Two threads increment a shared counter 10 000 times each. `increment()` takes the lock with `tryLock()` and a timeout, so the result is **20 000** and a thread never waits forever.

## Classes

| Class               | Responsibility                                                              |
|---------------------|-----------------------------------------------------------------------------|
| `Main`              | Entry point — submits 2 tasks, waits for them, prints the result            |
| `Counter`           | Shared counter protected with `ReentrantLock` — waits for the lock max 1 s  |
| `IncrementRunnable` | Calls `counter.increment()` 10 000 times, reports a skipped increment       |

## Key concepts

| Concept                       | Where               | Why                                                                  |
|-------------------------------|---------------------|----------------------------------------------------------------------|
| `ReentrantLock`               | `Counter`           | Explicit lock — same guarantee as `synchronized`, more options       |
| `tryLock(1, SECONDS)`         | `Counter`           | Waits for the lock at most 1 s; returns `false` instead of blocking forever |
| `unlock()` in `finally`       | `Counter`           | The lock is always released, even after an exception                 |
| `lock()` in getter            | `Counter`           | Guarantees the reading thread sees the latest value                  |
| `InterruptedException`        | `IncrementRunnable` | `tryLock()` with a timeout can be interrupted while waiting          |
| `executor.awaitTermination()` | `Main`              | Waits until both tasks finish before printing the result             |

## How it works

| Step | Thread 1                         | Thread 2                          | `count` |
|------|----------------------------------|-----------------------------------|---------|
| 1    | `tryLock()` — success, reads `5` | `tryLock()` — waits (max 1 s)     | 5       |
| 2    | writes `5 + 1`, `unlock()`       | waits                             | 6       |
| 3    |                                  | gets the lock, reads `6`          | 6       |
| 4    |                                  | writes `6 + 1`, `unlock()`        | 7       |

Two increments, `count` grew by 2 — no update is lost.
If the lock were held longer than 1 s, `tryLock()` would return `false` and the increment would be skipped.

## Lock - pattern

```java
lock.lock();          // or: if (lock.tryLock(1, TimeUnit.SECONDS)) { ... }
try {
    count++;          // critical section
} finally {
    lock.unlock();    // always in finally
}
```

## Lock - methods

| Method                      | Behavior                                                         |
|-----------------------------|------------------------------------------------------------------|
| `lock()`                    | Waits until the lock is free — like `synchronized`               |
| `tryLock()`                 | Takes the lock only if free now; returns `true` / `false` at once |
| `tryLock(time, unit)`       | Waits at most `time`; returns `false` on timeout                 |
| `lockInterruptibly()`       | Waits, but can be interrupted                                    |
| `unlock()`                  | Releases the lock                                                |

## ReentrantLock vs synchronized

| Feature                  | `ReentrantLock`                          | `synchronized`                     |
|--------------------------|------------------------------------------|------------------------------------|
| Release                  | Manual — `unlock()` in `finally`         | Automatic — end of block / method  |
| Timeout                  | Yes — `tryLock(time, unit)`              | No                                 |
| Interruptible waiting    | Yes — `lockInterruptibly()`              | No                                 |
| Fair mode                | Yes — `new ReentrantLock(true)`          | No                                 |
| Many wait conditions     | Yes — `newCondition()`                   | No — one `wait()` / `notify()` set |
| Simplicity               | More code                                | Less code                          |

Rule: use `synchronized` by default; choose `ReentrantLock` when you need a timeout, interruption or fairness.

## Things to know

- Always `unlock()` in `finally` — a forgotten unlock blocks every other thread forever
- Call `unlock()` only after a **successful** `tryLock()` — otherwise `IllegalMonitorStateException`
- "Reentrant" — the thread holding the lock can take it again; it must call `unlock()` the same number of times
- `new ReentrantLock(true)` — **fair** mode: the longest-waiting thread gets the lock first, at the cost of performance

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

The result is the same on every run:

```
Expected: 20000
Actual:   20000
```

## Related projects

| Project                            | Difference                                    |
|------------------------------------|-----------------------------------------------|
| `java-threads-lock-race-condition` | Same counter without a lock — result < 20 000 |
| `java-threads-lock-synchronized`   | `synchronized` — lock on the object           |
| `java-threads-lock-atomic`         | `AtomicInteger` — no lock                     |

## Project structure

```
java-threads-lock-reentrantlock/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Counter.java
│   └── IncrementRunnable.java
└── README.md
```
