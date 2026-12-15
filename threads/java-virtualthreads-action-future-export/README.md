## Goal

Educational project showing how to work with **virtual threads** in plain Java using **ExecutorService**.
It simulates an export: 10 records are "saved" in parallel (e.g. to a database) and progress is printed as each save finishes.

Same scenario as `java-threads-action-future-export`, but each task gets its own virtual thread instead of a pool of 4 platform threads.

## Classes

| Class           | Responsibility                                                                          |
|-----------------|-----------------------------------------------------------------------------------------|
| `Main`          | Entry point — starts the export                                                         |
| `ExportService` | Submits 10 save tasks, one virtual thread each; at most 4 save at once; prints progress |
| `SaveService`   | `save()` — simulates a slow save by sleeping 1–5 seconds (random)                       |

## Key concepts

| Concept                                        | Where           | Why                                                            |
|------------------------------------------------|-----------------|----------------------------------------------------------------|
| `Thread.ofVirtual().name("save-", 1).factory()` | `ExportService` | Creates virtual threads named `save-1`, `save-2`, ... (default name is empty) |
| `Executors.newThreadPerTaskExecutor(factory)`  | `ExportService` | One new virtual thread per task — no pool                      |
| `try-with-resources` on `ExecutorService`      | `ExportService` | `close()` waits for all tasks (Java 19+)                       |
| `Semaphore(4)` + `acquire()` / `release()`     | `ExportService` | Limits saves to 4 at once — the pool size did this before      |
| `shutdown()` + `awaitTermination(...)`         | `ExportService` | Main thread waits until all tasks finish (or timeout)          |
| `shutdownNow()`                                | `ExportService` | On timeout — interrupts running tasks                          |
| `AtomicInteger`                                | `ExportService` | Thread-safe counter — `int++` would lose updates               |
| `Thread.sleep()`                               | `SaveService`   | Simulates waiting for I/O — a virtual thread frees its OS thread meanwhile |

## Platform threads vs virtual threads version

| Step                    | `java-threads-action-future-export` | `java-virtualthreads-action-future-export`   |
|-------------------------|-------------------------------------|----------------------------------------------|
| Executor                | `newFixedThreadPool(4)`             | `newThreadPerTaskExecutor(virtual factory)`  |
| Threads created         | 4, reused                           | 10, one per task                             |
| Limit of 4 saves        | Pool size                           | `Semaphore(4)`                               |
| Closing the executor    | `shutdown()` / `shutdownNow()`      | `try-with-resources` + the same methods      |

## Requirements

* Java 21+

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Tasks finish in random order. 10 thread names appear — one virtual thread per task:

```
Export started.
[save-1] finished. Progress: 1/10 (10%)
[save-3] finished. Progress: 2/10 (20%)
...
[save-9] finished. Progress: 10/10 (100%)
Export finished.
```

## Project structure

```
java-virtualthreads-action-future-export/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── ExportService.java
│   └── SaveService.java
└── README.md
```
