## Goal

Educational project showing how to work with threads in plain Java using **CompletableFuture**.
It simulates an export: 10 records are "saved" in parallel (e.g. to a database) and progress is printed as each save finishes.

Same scenario as `java-threads-action-future-export`, written with `CompletableFuture` instead of `ExecutorService.submit()`.

## Classes

| Class           | Responsibility                                                                 |
|-----------------|--------------------------------------------------------------------------------|
| `Main`          | Entry point — starts the export                                                |
| `ExportService` | Starts 10 save tasks on a pool of 4 threads, chains progress, waits for all    |
| `SaveService`   | `save()` — simulates a slow save by sleeping 1–5 seconds (random)              |

## Key concepts

| Concept                              | Where           | Why                                                         |
|--------------------------------------|-----------------|-------------------------------------------------------------|
| `Executors.newFixedThreadPool(4)`    | `ExportService` | Pool of 4 reusable threads — at most 4 saves run at once    |
| `CompletableFuture.runAsync(task, executor)` | `ExportService` | Starts a task that returns nothing, on our pool     |
| `thenRun()`                          | `ExportService` | Chains the next step (progress) right after the save        |
| `CompletableFuture.allOf(...)`       | `ExportService` | One future that completes when all tasks complete           |
| `get(timeout, unit)`                 | `ExportService` | Main thread waits for all tasks (or timeout)                |
| `try` / `finally` + `shutdownNow()`  | `ExportService` | Pool is always closed; on timeout running tasks are interrupted |
| `AtomicInteger`                      | `ExportService` | Thread-safe counter — `int++` would lose updates            |
| `InterruptedException`               | `SaveService`   | Restores the interrupt flag instead of swallowing it        |

## Future vs CompletableFuture version

| Step              | `action-future-export`                    | `action-completablefuture-export`         |
|-------------------|-------------------------------------------|-------------------------------------------|
| Start a task      | `executor.submit(task)`                   | `runAsync(task, executor)`                |
| Report progress   | Inside the task                           | Chained step — `thenRun()`                |
| Wait for all      | `shutdown()` + `awaitTermination()`       | `allOf(...).get(timeout)`                 |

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
[pool-1-thread-4] finished. Progress: 1/10 (10%)
[pool-1-thread-4] finished. Progress: 2/10 (20%)
...
[pool-1-thread-4] finished. Progress: 10/10 (100%)
Export finished.
```

## Project structure

```
java-threads-action-completablefuture-export/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── ExportService.java
│   └── SaveService.java
└── README.md
```
