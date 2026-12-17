## Goal

Educational project showing `ReentrantReadWriteLock` in plain Java.
3 readers and 1 writer share a price list. Readers read **at the same time**; the writer writes **alone** — it waits for the readers, and the readers wait for it.

## Classes

| Class            | Responsibility                                                    |
|------------------|-------------------------------------------------------------------|
| `Main`           | Entry point — starts 3 readers and 1 writer, waits for them       |
| `PriceList`      | Shared price — `read()` with read lock, `update()` with write lock |
| `ReaderRunnable` | Reads the price twice (each read takes 500 ms)                    |
| `WriterRunnable` | After 100 ms sets the price to 120 (takes 500 ms)                 |
| `Log`            | Prints time since start and thread name                           |

## Key concepts

| Concept                         | Where       | Why                                                        |
|---------------------------------|-------------|------------------------------------------------------------|
| `readLock()`                    | `PriceList` | Shared — many threads can hold it at once                  |
| `writeLock()`                   | `PriceList` | Exclusive — no readers, no other writers                   |
| `unlock()` in `finally`         | `PriceList` | The lock is always released                                |
| Fair mode (`true`)              | `PriceList` | A waiting writer is not overtaken by new readers           |
| Named threads                   | `Main`      | `reader-1`, `writer` — easy to follow in the output        |

## How it works

| Time        | Readers                         | Writer                                   |
|-------------|---------------------------------|------------------------------------------|
| 0–500 ms    | 3 readers read together (`100`) | at 100 ms wants to write — waits         |
| 500–1000 ms | want to read again — wait       | writes alone, price = `120`              |
| 1000–1500 ms| 3 readers read together (`120`) | done                                     |

Total: ~1.5 s. With `ReentrantLock` (one thread at a time) it would take 3.5 s.

## Who can hold the lock at once

|                 | Read lock held | Write lock held |
|-----------------|----------------|-----------------|
| Get read lock   | Yes            | No              |
| Get write lock  | No             | No              |

## ReadWriteLock vs ReentrantLock

| Feature              | `ReentrantReadWriteLock`              | `ReentrantLock`               |
|----------------------|---------------------------------------|-------------------------------|
| Readers at once      | Many                                  | 1                             |
| Writers at once      | 1                                     | 1                             |
| Best for             | Many reads, few writes (cache, config) | Reads and writes equally often |
| Cost                 | More bookkeeping                      | Lower                         |

## Things to know

- Pays off only when reads are frequent and **slow** — for short reads `ReentrantLock` or `synchronized` is often faster
- Non-fair mode (default) is faster, but under heavy reading a writer may wait a long time (writer starvation)
- Downgrade is allowed: holding the write lock, take the read lock, then release the write lock
- Upgrade is not: taking the write lock while holding the read lock → the thread deadlocks itself
- Alternative for reads without locking: `StampedLock` with optimistic reads

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Times differ slightly on every run:

```
[   0 ms] reader-2: reading started
[   0 ms] reader-1: reading started
[   0 ms] reader-3: reading started
[  93 ms] writer: wants to write
[ 587 ms] reader-3: read price 100
[ 587 ms] reader-1: read price 100
[ 588 ms] reader-2: read price 100
[ 589 ms] writer: writing started
[1103 ms] writer: price set to 120
[1103 ms] reader-3: reading started
[1103 ms] reader-1: reading started
[1103 ms] reader-2: reading started
[1607 ms] reader-3: read price 120
[1607 ms] reader-1: read price 120
[1607 ms] reader-2: read price 120
[1608 ms] main: all threads finished
```

## Related projects

| Project                           | Difference                              |
|-----------------------------------|-----------------------------------------|
| `java-threads-lock-reentrantlock` | One thread at a time, readers too       |
| `java-threads-synchronizer-semaphore` | At most N threads, no reader/writer split |

## Project structure

```
java-threads-lock-readwritelock/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── PriceList.java
│   ├── ReaderRunnable.java
│   ├── WriterRunnable.java
│   └── Log.java
└── README.md
```
