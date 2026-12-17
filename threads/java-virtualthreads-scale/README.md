## Goal

Educational project showing why **virtual threads** scale for waiting tasks in plain Java.
10 000 tasks each sleep 1 s (like waiting for a database or HTTP call). They are run twice:

| Executor                              | Tasks at once | Time   |
|---------------------------------------|---------------|--------|
| `newVirtualThreadPerTaskExecutor()`   | 10 000        | ~1 s   |
| `newFixedThreadPool(100)`             | 100           | ~100 s |

Companion of `java-virtualthreads-*-export/import`. The difference: there a `Semaphore(4)` limits work on purpose; here there is no limit at all.

## Classes

| Class       | Responsibility                                              |
|-------------|-------------------------------------------------------------|
| `Main`      | Entry point — runs 10 000 tasks on each executor, prints time |
| `SleepTask` | Sleeps 1 s — simulates waiting for I/O, no CPU work         |

## Key concepts

| Concept                                  | Where       | Why                                                          |
|------------------------------------------|-------------|--------------------------------------------------------------|
| `Executors.newVirtualThreadPerTaskExecutor()` | `Main` | One new virtual thread per task — 10 000 threads, cheap      |
| `Executors.newFixedThreadPool(100)`      | `Main`      | 100 platform threads — the other tasks wait in the queue     |
| `try (executor)`                         | `Main`      | `close()` waits until every task has finished (Java 19+)     |
| `Thread.sleep()`                         | `SleepTask` | A sleeping virtual thread gets off its carrier — the OS thread is free |

## Why the difference

| Step                 | Pool of 100                               | Virtual threads                            |
|----------------------|-------------------------------------------|--------------------------------------------|
| Task sleeps          | Holds 1 of 100 OS threads                 | Gets off its carrier, holds no OS thread   |
| Waves                | 10 000 / 100 = 100 waves of 1 s           | 1 wave — all sleep at once                 |
| Why not 10 000 platform threads | ~1 MB stack each — ~10 GB, OS limits | A few hundred bytes each            |

## Things to know

- Gain comes only from **waiting** — 10 000 CPU-heavy tasks would not finish faster
- No limit can be a problem — e.g. a database with 20 connections. Use a `Semaphore`, as in `java-virtualthreads-*-export/import`

## Requirements

* Java 21+

## Run

Takes about 100 s (the pool part):

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

```
10000 tasks, each sleeps 1 s
Virtual threads (one per task): started...
Virtual threads (one per task): finished in 1 s
Pool of 100 platform threads: started...
Pool of 100 platform threads: finished in 100 s
```

## Related projects

| Project                              | Difference                                         |
|--------------------------------------|----------------------------------------------------|
| `java-virtualthreads-future-export`  | Virtual threads, limited to 4 at once by `Semaphore` |
| `java-threads-forkjoin-recursivetask` | CPU work — where platform threads fit better      |

## Project structure

```
java-virtualthreads-scale/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── SleepTask.java
└── README.md
```
