## Goal

Educational project showing how to work with threads in plain Java using **CompletableFuture**.
It simulates an import: 10 records are "loaded" in parallel (e.g. from an external system), progress is printed as each load finishes, and all loaded records are collected at the end.

Same scenario as `java-threads-action-future-import`, written with `CompletableFuture` instead of `Callable` + `Future`.
Companion of `java-threads-action-completablefuture-export`. The difference: export tasks return nothing (`runAsync()`), import tasks return data (`supplyAsync()`).

## Classes

| Class           | Responsibility                                                                     |
|-----------------|------------------------------------------------------------------------------------|
| `Main`          | Entry point — starts the import                                                    |
| `ImportService` | Starts 10 load tasks on a pool of 4 threads, chains progress, collects results     |
| `LoadService`   | `load(recordId)` — simulates a slow load by sleeping 1–5 seconds, returns a record |

## Key concepts

| Concept                                        | Where           | Why                                                              |
|------------------------------------------------|-----------------|------------------------------------------------------------------|
| `Executors.newFixedThreadPool(4)`              | `ImportService` | Pool of 4 reusable threads — at most 4 loads run at once         |
| `CompletableFuture.supplyAsync(task, executor)` | `ImportService` | Starts a task that returns a value, on our pool                 |
| `thenApply()`                                  | `ImportService` | Chains the next step — gets the record, reports progress, passes it on |
| `CompletableFuture.allOf(...)`                 | `ImportService` | One future that completes when all tasks complete                |
| `allOf(...).thenApply(...)`                    | `ImportService` | Turns "all done" into the list of records                        |
| `join()`                                       | `ImportService` | Returns the result; no checked exceptions (unlike `get()`)       |
| `get(timeout, unit)`                           | `ImportService` | Main thread waits for the final list (or timeout)                |
| `try` / `finally` + `shutdownNow()`            | `ImportService` | Pool is always closed; on timeout running tasks are interrupted  |
| `AtomicInteger`                                | `ImportService` | Thread-safe counter — `int++` would lose updates                 |
| Unchecked exception instead of `InterruptedException` | `LoadService` | A `Supplier` cannot throw checked exceptions (a `Callable` can) |

## Future vs CompletableFuture version

| Step              | `action-future-import`                 | `action-completablefuture-import`           |
|-------------------|----------------------------------------|---------------------------------------------|
| Start a task      | `executor.submit(callable)`            | `supplyAsync(supplier, executor)`           |
| Report progress   | Inside the task                        | Chained step — `thenApply()`                |
| Collect results   | `get()` on each `Future`, one by one   | `allOf(...).thenApply(...)` → one list      |
| Checked exceptions in task | Allowed (`Callable`)          | Not allowed (`Supplier`)                    |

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
[pool-1-thread-1] loaded Record-1. Progress: 1/10 (10%)
[pool-1-thread-2] loaded Record-2. Progress: 2/10 (20%)
...
[pool-1-thread-3] loaded Record-7. Progress: 10/10 (100%)
Import finished. Imported records: [Record-1, Record-2, ..., Record-10]
```

## Project structure

```
java-threads-action-completablefuture-import/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── ImportService.java
│   └── LoadService.java
└── README.md
```
