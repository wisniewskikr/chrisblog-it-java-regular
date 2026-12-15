## Goal

Educational project showing how to work with **virtual threads** in plain Java using **ExecutorService**, **Callable** and **Future**.
It simulates an import: 10 records are "loaded" in parallel (e.g. from an external system), progress is printed as each load finishes, and all loaded records are collected at the end.

Same scenario as `java-threads-action-future-import`, but each task gets its own virtual thread instead of a pool of 4 platform threads.
Companion of `java-virtualthreads-action-future-export`. The difference: export tasks return nothing (`Runnable`), import tasks return data (`Callable` → `Future`).

## Classes

| Class           | Responsibility                                                                          |
|-----------------|-----------------------------------------------------------------------------------------|
| `Main`          | Entry point — starts the import                                                         |
| `ImportService` | Submits 10 load tasks, one virtual thread each; at most 4 load at once; collects results |
| `LoadService`   | `load(recordId)` — simulates a slow load by sleeping 1–5 seconds, returns a record      |

## Key concepts

| Concept                                        | Where           | Why                                                            |
|------------------------------------------------|-----------------|----------------------------------------------------------------|
| `Thread.ofVirtual().name("load-", 1).factory()` | `ImportService` | Creates virtual threads named `load-1`, `load-2`, ... (default name is empty) |
| `Executors.newThreadPerTaskExecutor(factory)`  | `ImportService` | One new virtual thread per task — no pool                      |
| `try-with-resources` on `ExecutorService`      | `ImportService` | `close()` waits for all tasks (Java 19+)                       |
| `Semaphore(4)` + `acquire()` / `release()`     | `ImportService` | Limits loads to 4 at once — the pool size did this before      |
| `executor.submit(callable)`                    | `ImportService` | Queues a task that returns a value; gives back a `Future`      |
| `Future.get()`                                 | `ImportService` | Waits for the task and returns its result                      |
| `AtomicInteger`                                | `ImportService` | Thread-safe counter — `int++` would lose updates               |
| `throws InterruptedException`                  | `LoadService`   | A `Callable` may throw checked exceptions (a `Runnable` cannot) |

## Platform threads vs virtual threads version

| Step                    | `java-threads-action-future-import` | `java-virtualthreads-action-future-import`   |
|-------------------------|-------------------------------------|----------------------------------------------|
| Executor                | `newFixedThreadPool(4)`             | `newThreadPerTaskExecutor(virtual factory)`  |
| Threads created         | 4, reused                           | 10, one per task                             |
| Limit of 4 loads        | Pool size                           | `Semaphore(4)`                               |
| Closing the executor    | `try` / `finally` + `shutdown()`    | `try-with-resources`                         |

## Requirements

* Java 21+

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Loads finish in random order, but results are collected in submit order:

```
Import started.
[load-2] loaded Record-2. Progress: 1/10 (10%)
[load-3] loaded Record-3. Progress: 2/10 (20%)
...
[load-10] loaded Record-10. Progress: 10/10 (100%)
Import finished. Imported records: [Record-1, Record-2, ..., Record-10]
```

## Project structure

```
java-virtualthreads-action-future-import/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── ImportService.java
│   └── LoadService.java
└── README.md
```
