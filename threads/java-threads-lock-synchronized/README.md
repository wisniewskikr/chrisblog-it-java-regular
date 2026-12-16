## Goal

Educational project showing how to fix a **race condition** with `synchronized` in plain Java.
Two threads increment a shared counter 10 000 times each. The `increment()` method is `synchronized`, so the result is always **20 000**.

## Classes

| Class               | Responsibility                                                     |
|---------------------|--------------------------------------------------------------------|
| `Main`              | Entry point — submits 2 tasks, waits for them, prints the result   |
| `Counter`           | Shared counter with `synchronized` methods — thread-safe           |
| `IncrementRunnable` | Calls `counter.increment()` 10 000 times                           |

## Key concepts

| Concept                              | Where     | Why                                                                  |
|--------------------------------------|-----------|----------------------------------------------------------------------|
| `synchronized` method                | `Counter` | Only one thread at a time runs it — `count++` is no longer interleaved |
| Lock on `this`                       | `Counter` | A `synchronized` method locks the object it is called on              |
| `synchronized` getter                | `Counter` | Guarantees the reading thread sees the latest value                   |
| `executor.awaitTermination()`        | `Main`    | Waits until both tasks finish before printing the result              |

## How it works

| Step | Thread 1                    | Thread 2                    | `count` |
|------|-----------------------------|-----------------------------|---------|
| 1    | takes the lock, reads `5`   | waits for the lock          | 5       |
| 2    | writes `5 + 1`, frees lock  | waits for the lock          | 6       |
| 3    |                             | takes the lock, reads `6`   | 6       |
| 4    |                             | writes `6 + 1`, frees lock  | 7       |

Two increments, `count` grew by 2 — no update is lost.

## synchronized - forms

| Form                          | Lock                      |
|-------------------------------|---------------------------|
| `synchronized` method         | `this`                    |
| `static synchronized` method  | `Counter.class`           |
| `synchronized (obj) { ... }`  | `obj` — any object        |

A block locks only the critical section, not the whole method:

```java
public void increment() {
    synchronized (this) {
        count++;
    }
}
```

## Things to know

- Threads must lock the **same** object — two `Counter` instances have two different locks
- `synchronized` is reentrant — a thread holding the lock can enter another `synchronized` method of the same object
- A waiting thread cannot be interrupted and has no timeout — for that use `ReentrantLock.tryLock()`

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

| Project                            | Difference                                  |
|------------------------------------|---------------------------------------------|
| `java-threads-lock-race-condition` | Same counter without a lock — result < 20 000 |
| `java-threads-lock-atomic`         | `AtomicInteger` — no lock                   |
| `java-threads-lock-reentrantlock`  | `ReentrantLock` — lock that can time out    |

## Project structure

```
java-threads-lock-synchronized/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Counter.java
│   └── IncrementRunnable.java
└── README.md
```
