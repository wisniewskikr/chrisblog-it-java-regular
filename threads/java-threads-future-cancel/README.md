## Goal

Educational project showing how to **stop a task that takes too long** in plain Java.
A slow export saves 10 records (0.5 s each). The main thread waits at most 1.7 s with `get(timeout)`, then calls `cancel(true)`.
The task gets an **interrupt**, stops after 3 records and does not finish the export.

## Classes

| Class                | Responsibility                                                          |
|----------------------|-------------------------------------------------------------------------|
| `Main`               | Entry point — waits with a timeout, cancels the task, checks its state  |
| `SlowExportCallable` | Saves 10 records; stops when interrupted                                |

## Key concepts

| Concept                       | Where                | Why                                                             |
|-------------------------------|----------------------|-----------------------------------------------------------------|
| `get(timeout, unit)`          | `Main`               | Waits at most the given time, then throws `TimeoutException`    |
| `TimeoutException`            | `Main`               | Task is **still running** — timeout does not stop it            |
| `cancel(true)`                | `Main`               | Marks the future cancelled and calls `interrupt()` on the task thread |
| `InterruptedException`        | `SlowExportCallable` | Thrown by `sleep()` when the thread is interrupted              |
| `isCancelled()` / `isDone()`  | `Main`               | Both `true` after a successful cancel                           |
| `CancellationException`       | `Main`               | Thrown by `get()` on a cancelled future                         |

## cancel(true) vs cancel(false)

| Call            | Task not started yet | Task running                               |
|-----------------|----------------------|--------------------------------------------|
| `cancel(false)` | Never runs           | Runs to the end; result is ignored         |
| `cancel(true)`  | Never runs           | Thread gets `interrupt()`                  |

## Interrupt is a request, not a kill

| Task code                                   | Reaction to `interrupt()`                                  |
|---------------------------------------------|------------------------------------------------------------|
| Blocking call (`sleep()`, `wait()`, `join()`, `BlockingQueue.take()`) | Throws `InterruptedException` at once |
| Computing loop                              | Nothing — must check `Thread.currentThread().isInterrupted()` itself |
| Classic blocking I/O (`InputStream.read()`) | Nothing — close the stream to stop it                      |

Rules:
- `catch (InterruptedException e)` — stop the work and call `Thread.currentThread().interrupt()` to keep the flag
- Never swallow `InterruptedException` with an empty `catch`

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

```
pool-1-thread-1: record 1 saved
pool-1-thread-1: record 2 saved
pool-1-thread-1: record 3 saved
main: timeout - cancelling the task
pool-1-thread-1: interrupted after 3 records - stopping
main: isCancelled = true, isDone = true
main: get() after cancel throws CancellationException
```

## Related projects

| Project                              | Difference                                     |
|--------------------------------------|------------------------------------------------|
| `java-threads-future-exception`      | `get()` throws `ExecutionException` — task failed |
| `java-threads-action-future-export`  | Same kind of export, runs to the end           |

## Project structure

```
java-threads-future-cancel/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── SlowExportCallable.java
└── README.md
```
