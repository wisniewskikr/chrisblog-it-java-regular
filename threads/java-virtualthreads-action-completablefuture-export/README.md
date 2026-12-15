## Goal

Educational project showing how to work with **virtual threads** in plain Java using **CompletableFuture**.
It simulates an export: 10 records are "saved" in parallel (e.g. to a database) and progress is printed as each save finishes.

Same scenario as `java-threads-action-completablefuture-export`, but each task gets its own virtual thread instead of a pool of 4 platform threads.

## Classes

| Class           | Responsibility                                                                          |
|-----------------|-----------------------------------------------------------------------------------------|
| `Main`          | Entry point — starts the export                                                         |
| `ExportService` | Starts 10 save tasks, one virtual thread each; at most 4 save at once; chains progress  |
| `SaveService`   | `save()` — simulates a slow save by sleeping 1–5 seconds (random)                       |

## Key concepts

| Concept                                        | Where           | Why                                                            |
|------------------------------------------------|-----------------|----------------------------------------------------------------|
| `Thread.ofVirtual().name("save-", 1).factory()` | `ExportService` | Creates virtual threads named `save-1`, `save-2`, ... (default name is empty) |
| `Executors.newThreadPerTaskExecutor(factory)`  | `ExportService` | One new virtual thread per task — no pool                      |
| `try-with-resources` on `ExecutorService`      | `ExportService` | `close()` waits for all tasks (Java 19+)                       |
| `Semaphore(4)` + `acquire()` / `release()`     | `ExportService` | Limits saves to 4 at once — the pool size did this before      |
| `runAsync(task, executor)`                     | `ExportService` | Executor is required — without it the task runs on `ForkJoinPool.commonPool()` (platform threads) |
| `thenRun()`                                    | `ExportService` | Chains progress right after the save, on the same virtual thread |
| `CompletableFuture.allOf(...).get(timeout)`    | `ExportService` | Main thread waits for all tasks (or timeout)                   |
| `AtomicInteger`                                | `ExportService` | Thread-safe counter — `int++` would lose updates               |

## Platform threads vs virtual threads version

| Step                    | `java-threads-action-completablefuture-export` | `java-virtualthreads-action-completablefuture-export` |
|-------------------------|------------------------------------------------|-------------------------------------------------------|
| Executor                | `newFixedThreadPool(4)`                        | `newThreadPerTaskExecutor(virtual factory)`           |
| Threads created         | 4, reused                                      | 10, one per task                                      |
| Limit of 4 saves        | Pool size                                      | `Semaphore(4)`                                        |
| Closing the executor    | `try` / `finally` + `shutdownNow()`            | `try-with-resources`                                  |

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
[save-2] finished. Progress: 1/10 (10%)
[save-4] finished. Progress: 2/10 (20%)
...
[save-10] finished. Progress: 10/10 (100%)
Export finished.
```

## Project structure

```
java-virtualthreads-action-completablefuture-export/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── ExportService.java
│   └── SaveService.java
└── README.md
```
