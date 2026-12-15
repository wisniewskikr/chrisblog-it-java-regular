## Goal

Educational project showing how to work with threads in plain Java using **ExecutorService**.
It simulates an export: 10 records are "saved" in parallel (e.g. to a database) and progress is printed as each save finishes.

## Classes

| Class           | Responsibility                                                              |
|-----------------|-----------------------------------------------------------------------------|
| `Main`          | Entry point — starts the export                                             |
| `ExportService` | Submits 10 save tasks to a pool of 4 threads, waits for all, prints progress |
| `SaveService`   | `save()` — simulates a slow save by sleeping 1–5 seconds (random)           |

## Key concepts

| Concept                              | Where           | Why                                                          |
|--------------------------------------|-----------------|--------------------------------------------------------------|
| `Executors.newFixedThreadPool(4)`    | `ExportService` | Pool of 4 reusable threads — at most 4 saves run at once     |
| `executor.submit(task)`              | `ExportService` | Queues a task; a free pool thread picks it up                |
| `executor.shutdown()`                | `ExportService` | Stops accepting new tasks; submitted ones still run          |
| `executor.awaitTermination(...)`     | `ExportService` | Main thread waits until all tasks finish (or timeout)        |
| `executor.shutdownNow()`             | `ExportService` | On timeout — interrupts running tasks                        |
| `AtomicInteger`                      | `ExportService` | Thread-safe counter — `int++` would lose updates             |
| `Thread.sleep()`                     | `SaveService`   | Simulates a slow operation                                   |
| `InterruptedException`               | `SaveService`   | Restores the interrupt flag instead of swallowing it         |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Tasks finish in random order. Only 4 thread names appear — threads are reused:

```
Export started.
[pool-1-thread-3] finished. Progress: 1/10 (10%)
[pool-1-thread-1] finished. Progress: 2/10 (20%)
...
[pool-1-thread-3] finished. Progress: 10/10 (100%)
Export finished.
```

## Project structure

```
java-threads-action-future-export/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── ExportService.java
│   └── SaveService.java
└── README.md
```
