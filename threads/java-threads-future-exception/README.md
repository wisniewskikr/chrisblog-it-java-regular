## Goal

Educational project showing what happens when a task run by **ExecutorService** throws an exception in plain Java.
Two tasks run in parallel: one returns a record, the other throws. The error is **stored in the `Future`** and comes out only when the main thread calls `get()` — wrapped in `ExecutionException`.

Companion of `java-threads-completablefuture-exception`. The difference: here the error comes out of `get()`; there it is handled inside the chain.

## Classes

| Class                | Responsibility                                                    |
|----------------------|-------------------------------------------------------------------|
| `Main`               | Entry point — submits 2 tasks, calls `get()` and catches `ExecutionException` |
| `LoadRecordCallable` | `Callable` that returns a record, or throws for an empty one      |

## Key concepts

| Concept                    | Where                | Why                                                         |
|----------------------------|----------------------|-------------------------------------------------------------|
| Exception in `call()`      | `LoadRecordCallable` | Does not crash the pool thread — it is stored in the `Future` |
| `future.get()`             | `Main`               | Returns the result, or throws the stored error              |
| `ExecutionException`       | `Main`               | Wrapper of the error thrown by the task                     |
| `e.getCause()`             | `Main`               | The real error — here `IllegalArgumentException`            |

## Where the error goes

| How the task is started           | Error                                                      |
|-----------------------------------|------------------------------------------------------------|
| `submit(callable)` / `submit(runnable)` | Stored in the `Future` — **lost silently** if nobody calls `get()` |
| `execute(runnable)`               | Printed by the thread's uncaught exception handler         |
| `new Thread(runnable).start()`    | Printed by the thread's uncaught exception handler         |

Rule: after `submit()` always call `get()` — or the error is never seen.

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Both tasks finish before `main` sees the error:

```
pool-1-thread-2: load ''
pool-1-thread-1: load 'john'
main: both tasks finished, no error seen yet
main: Loaded: john
main: caught ExecutionException, cause: java.lang.IllegalArgumentException: record is empty
```

## Related projects

| Project                                    | Difference                                |
|--------------------------------------------|-------------------------------------------|
| `java-threads-future-callable`             | Same `Callable` + `Future`, no errors     |
| `java-threads-completablefuture-exception` | Error handled inside a chain              |
| `java-threads-future-cancel`               | Other exceptions of `get()`: timeout, cancel |

## Project structure

```
java-threads-future-exception/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── LoadRecordCallable.java
└── README.md
```
