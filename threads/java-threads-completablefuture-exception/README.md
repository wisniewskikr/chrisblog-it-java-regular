## Goal

Educational project showing how to **handle errors inside a `CompletableFuture` chain** in plain Java.
Pipeline: **load → process → save**. For an empty record `process` throws an exception — `save` is skipped and the error goes down the chain.
The chain is run 3 ways: with `exceptionally()`, with `handle()`, and without handling (`join()` throws).

Companion of `java-threads-future-exception`. The difference: there the error comes out of `get()`; here it is handled inside the chain.

## Classes

| Class            | Responsibility                                                     |
|------------------|--------------------------------------------------------------------|
| `Main`           | Entry point — runs the pipeline for a good and an empty record, handles errors |
| `RecordPipeline` | `run()` builds the chain; `process()` throws for an empty record    |

## Key concepts

| Concept                 | Where            | Why                                                                     |
|-------------------------|------------------|-------------------------------------------------------------------------|
| Exception in `thenApply` | `RecordPipeline` | Future completes **exceptionally**; next `thenApply` steps are skipped  |
| `exceptionally(fn)`     | `Main`           | Called **only on error** — returns a fallback value                     |
| `handle((result, ex) -> ...)` | `Main`     | Called **always** — gets the result or the error                        |
| `CompletionException`   | `Main`           | Wrapper of the real error — use `getCause()`                            |
| `join()`                | `Main`           | Throws `CompletionException` if nobody handled the error               |

## exceptionally vs handle vs whenComplete

| Method          | Called          | Gets              | Can change result  | Use when                          |
|-----------------|-----------------|-------------------|--------------------|-----------------------------------|
| `exceptionally` | Only on error   | Error             | Yes — fallback     | Replace an error with a default   |
| `handle`        | Always          | Result or error   | Yes                | Map both cases to one value       |
| `whenComplete`  | Always          | Result or error   | No — passes it on  | Logging, cleanup                  |

## join() vs get()

| Method  | Error thrown           | Checked exception | Cause            |
|---------|------------------------|-------------------|------------------|
| `join()` | `CompletionException` | No                | `e.getCause()`   |
| `get()`  | `ExecutionException`  | Yes               | `e.getCause()`   |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

For the empty record there is no `save` step:

```
exceptionally() - record 'john'
  pool-1-thread-1: load 'john'
  pool-1-thread-1: process 'john'
  pool-1-thread-1: save 'JOHN'
  result: Saved: JOHN
handle() - record 'john'
  pool-1-thread-2: load 'john'
  pool-1-thread-2: process 'john'
  pool-1-thread-2: save 'JOHN'
  result: Saved: JOHN
exceptionally() - record ''
  pool-1-thread-1: load ''
  pool-1-thread-1: process ''
  result: Fallback: UNKNOWN
handle() - record ''
  pool-1-thread-2: load ''
  pool-1-thread-2: process ''
  result: Error: record is empty
join() without handling - record ''
  pool-1-thread-1: load ''
  pool-1-thread-1: process ''
  caught CompletionException, cause: java.lang.IllegalArgumentException: record is empty
```

## Related projects

| Project                                | Difference                                   |
|----------------------------------------|----------------------------------------------|
| `java-threads-future-exception`        | Error thrown by `Future.get()`               |
| `java-threads-completablefuture-chain` | Same kind of chain, no errors                |

## Project structure

```
java-threads-completablefuture-exception/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── RecordPipeline.java
└── README.md
```
