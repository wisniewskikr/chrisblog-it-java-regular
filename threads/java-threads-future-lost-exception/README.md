## Goal

Educational project showing how an exception thrown by a task can be **lost** in plain Java.
The same failing task is run 3 times on a pool whose threads have an `UncaughtExceptionHandler`:
1. `submit()` without `get()` — error lost, nothing printed
2. `execute()` — error leaves the thread, the handler prints it
3. `submit()` with `get()` — error comes out as `ExecutionException`

Companion of `java-threads-future-exception`. The difference: there `get()` passes the error on; here nobody calls `get()` and the error disappears.

## Classes

| Class                     | Responsibility                                                    |
|---------------------------|-------------------------------------------------------------------|
| `Main`                    | Entry point — creates the pool and runs the 3 steps               |
| `SaveRecordRunnable`      | `Runnable` that throws `IllegalArgumentException` for an empty record |
| `LoggingExceptionHandler` | `UncaughtExceptionHandler` — prints which thread failed and why   |

## Key concepts

| Concept                                     | Where                     | Why                                                       |
|---------------------------------------------|---------------------------|-----------------------------------------------------------|
| `Thread.ofPlatform().uncaughtExceptionHandler(...).factory()` | `Main` | Every pool thread gets the handler                  |
| `submit(runnable)`                          | `Main`                    | Wraps the task in a `Future`, which **catches** the error |
| `execute(runnable)`                         | `Main`                    | Runs the task as is — the error leaves the thread         |
| `UncaughtExceptionHandler`                  | `LoggingExceptionHandler` | Called by the JVM when an error leaves `run()`            |
| `future.get()`                              | `Main`                    | Throws the stored error as `ExecutionException`           |

## Where the error goes

| How the task is started   | Handler called | Error seen                          |
|---------------------------|----------------|-------------------------------------|
| `submit()`, no `get()`    | No             | **Never** — lost silently           |
| `execute()`               | Yes            | Printed by the handler              |
| `submit()` + `get()`      | No             | Thrown by `get()` (`ExecutionException`) |

## How to avoid lost errors

- After `submit()` always call `get()`
- Or use `execute()` for fire-and-forget tasks, with a handler set
- Or catch and log the error inside the task itself

## Requirements

* Java 21+ (`Thread.ofPlatform()`)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

```
--- 1. submit() without get() ---
worker-1: save ''
main: nothing printed - the error is lost
--- 2. execute() ---
worker-2: save ''
handler: worker-2 failed: java.lang.IllegalArgumentException: record is empty
--- 3. submit() with get() ---
worker-1: save ''
main: caught ExecutionException, cause: java.lang.IllegalArgumentException: record is empty
```

## Related projects

| Project                                    | Difference                                 |
|--------------------------------------------|--------------------------------------------|
| `java-threads-future-exception`            | `get()` is always called — error passed on |
| `java-threads-completablefuture-exception` | Error handled inside a chain               |

## Project structure

```
java-threads-future-lost-exception/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── SaveRecordRunnable.java
│   └── LoggingExceptionHandler.java
└── README.md
```
