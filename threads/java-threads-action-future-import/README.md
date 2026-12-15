## Goal

Educational project showing how to work with threads in plain Java using **ExecutorService**, **Callable** and **Future**.
It simulates an import: 10 records are "loaded" in parallel (e.g. from an external system), progress is printed as each load finishes, and all loaded records are collected at the end.

Companion of `java-threads-action-future-export`. The difference: export tasks return nothing (`Runnable`), import tasks return data (`Callable` → `Future`).

## Classes

| Class           | Responsibility                                                                     |
|-----------------|------------------------------------------------------------------------------------|
| `Main`          | Entry point — starts the import                                                    |
| `ImportService` | Submits 10 load tasks to a pool of 4 threads, prints progress, collects results    |
| `LoadService`   | `load(recordId)` — simulates a slow load by sleeping 1–5 seconds, returns a record |

## Key concepts

| Concept                           | Where           | Why                                                             |
|-----------------------------------|-----------------|-----------------------------------------------------------------|
| `Executors.newFixedThreadPool(4)` | `ImportService` | Pool of 4 reusable threads — at most 4 loads run at once        |
| `executor.submit(callable)`       | `ImportService` | Queues a task that returns a value; gives back a `Future`       |
| `Future.get()`                    | `ImportService` | Waits for the task and returns its result                       |
| `ExecutionException`              | `ImportService` | Thrown by `get()` when the task failed — wraps the real cause   |
| `try` / `finally` + `shutdown()`  | `ImportService` | Pool is always closed, even when a task fails                   |
| `AtomicInteger`                   | `ImportService` | Thread-safe counter — `int++` would lose updates                |
| `throws InterruptedException`     | `LoadService`   | A `Callable` may throw checked exceptions (a `Runnable` cannot) |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Loads finish in random order, but results are collected in submit order:

```
Import started.
[pool-1-thread-2] loaded Record-2. Progress: 1/10 (10%)
[pool-1-thread-3] loaded Record-3. Progress: 2/10 (20%)
...
[pool-1-thread-2] loaded Record-8. Progress: 10/10 (100%)
Import finished. Imported records: [Record-1, Record-2, ..., Record-10]
```

## Project structure

```
java-threads-action-future-import/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── ImportService.java
│   └── LoadService.java
└── README.md
```
