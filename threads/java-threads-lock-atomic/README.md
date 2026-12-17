## Goal

Educational project showing how to fix a **race condition** with `AtomicInteger` in plain Java — **without a lock**.
Two threads increment a shared counter 10 000 times each. `incrementAndGet()` is atomic, so the result is always **20 000**.

## Classes

| Class               | Responsibility                                                     |
|---------------------|--------------------------------------------------------------------|
| `Main`              | Entry point — submits 2 tasks, waits for them, prints the result   |
| `Counter`           | Shared counter backed by `AtomicInteger` — thread-safe, no lock    |
| `IncrementRunnable` | Calls `counter.increment()` 10 000 times                           |

## Key concepts

| Concept                       | Where     | Why                                                                     |
|-------------------------------|-----------|-------------------------------------------------------------------------|
| `AtomicInteger`               | `Counter` | An `int` whose operations are atomic — read, change and write in one step |
| `incrementAndGet()`           | `Counter` | Atomic `count++` — no update is lost                                    |
| `get()`                       | `Counter` | Always returns the latest value (`volatile` semantics)                  |
| `final` field                 | `Counter` | The reference never changes — only the value inside it                  |
| `executor.awaitTermination()` | `Main`    | Waits until both tasks finish before printing the result                |

## How it works

`incrementAndGet()` uses **CAS** (compare-and-set) — a single CPU instruction:
"set the new value **only if** the current value is still the one I read".

| Step | Thread 1                         | Thread 2                         | `count` |
|------|----------------------------------|----------------------------------|---------|
| 1    | reads `5`                        | reads `5`                        | 5       |
| 2    | CAS(`5` → `6`) — success         |                                  | 6       |
| 3    |                                  | CAS(`5` → `6`) — fails, value is `6` | 6   |
| 4    |                                  | reads `6`, CAS(`6` → `7`) — success | 7    |

Two increments, `count` grew by 2. No thread waits — a failed CAS simply retries.

## AtomicInteger - common methods

| Method                  | Equivalent           |
|-------------------------|----------------------|
| `get()`                 | `count`              |
| `set(v)`                | `count = v`          |
| `incrementAndGet()`     | `++count`            |
| `getAndIncrement()`     | `count++`            |
| `addAndGet(n)`          | `count += n`         |
| `compareAndSet(a, b)`   | `if (count == a) count = b` — atomically, returns `true` on success |
| `updateAndGet(x -> ...)`| any function, applied atomically |

Other atomic classes: `AtomicLong`, `AtomicBoolean`, `AtomicReference<T>`, `LongAdder` (faster under heavy contention).

## Atomic vs synchronized

| Feature           | `AtomicInteger`                         | `synchronized`                          |
|-------------------|-----------------------------------------|-----------------------------------------|
| Lock              | No — CAS                                | Yes — monitor of the object             |
| Waiting threads   | None — failed CAS retries               | Blocked until the lock is free          |
| Protects          | **One** variable                        | Any block of code, many variables       |
| Speed             | Faster for a single counter             | Slower under contention                 |

## Things to know

- Atomic only for **one** operation — `if (count.get() < 10) count.incrementAndGet();` is still a race condition; use `updateAndGet()` or a lock
- Two atomic variables changed together are **not** atomic as a pair — use a lock
- Under very heavy contention many CAS retries waste CPU — `LongAdder` spreads the counter across cells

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
| `java-threads-lock-reentrantlock`  | `ReentrantLock` — lock that can time out      |

## Project structure

```
java-threads-lock-atomic/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Counter.java
│   └── IncrementRunnable.java
└── README.md
```
