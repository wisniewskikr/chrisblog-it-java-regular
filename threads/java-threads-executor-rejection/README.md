## Goal

Educational project showing what happens when a thread pool is **full** in plain Java.
A `ThreadPoolExecutor` has 1 thread and a queue of 2 — room for 3 tasks. 5 export tasks (1 s each) are submitted, twice:
1. `AbortPolicy` — tasks 4 and 5 are rejected with `RejectedExecutionException`
2. `CallerRunsPolicy` — task 4 runs in the main thread, so main cannot submit more until it ends — all 5 done

## Classes

| Class        | Responsibility                                              |
|--------------|-------------------------------------------------------------|
| `Main`       | Entry point — creates the pool and submits 5 tasks per policy |
| `ExportTask` | Prints the thread name and sleeps 1 s (slow export)         |

## Key concepts

| Concept                           | Where  | Why                                                           |
|-----------------------------------|--------|---------------------------------------------------------------|
| `new ThreadPoolExecutor(...)`     | `Main` | Pool with a chosen size, queue and rejection policy           |
| `ArrayBlockingQueue<>(2)`         | `Main` | Bounded queue — when full, new tasks are rejected             |
| `RejectedExecutionHandler`        | `Main` | Decides what to do with a task that does not fit              |
| `RejectedExecutionException`      | `Main` | Thrown by `execute()` under `AbortPolicy`                     |

## Rejection policies

| Policy                | What happens to the task                      | Effect                                   |
|-----------------------|-----------------------------------------------|------------------------------------------|
| `AbortPolicy` (default) | `RejectedExecutionException`                | Caller must handle it                    |
| `CallerRunsPolicy`    | Runs in the submitting thread                 | Producer slows down — natural back-pressure |
| `DiscardPolicy`       | Dropped silently                              | Task lost                                |
| `DiscardOldestPolicy` | Oldest queued task dropped, new one queued    | Old task lost                            |

## Things to know

- `Executors.newFixedThreadPool(n)` has an **unbounded** queue — it never rejects, it grows until memory runs out
- A bounded queue + a policy makes overload visible
- A pool after `shutdown()` also rejects new tasks

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

With `CallerRunsPolicy`, task 4 runs in `main` — so task 5 is submitted only after 1 s:

```
--- 1. AbortPolicy ---
pool-1-thread-1: export task 1
main: task 1 submitted after 0 ms
main: task 2 submitted after 0 ms
main: task 3 submitted after 0 ms
main: task 4 REJECTED - pool and queue are full
main: task 5 REJECTED - pool and queue are full
pool-1-thread-1: export task 2
pool-1-thread-1: export task 3
main: all done after 3000 ms
--- 2. CallerRunsPolicy ---
main: task 1 submitted after 0 ms
main: task 2 submitted after 0 ms
main: task 3 submitted after 0 ms
main: export task 4
pool-2-thread-1: export task 1
main: task 4 submitted after 1000 ms
main: task 5 submitted after 1000 ms
pool-2-thread-1: export task 2
pool-2-thread-1: export task 3
pool-2-thread-1: export task 5
main: all done after 4000 ms
```

## Related projects

| Project                                        | Difference                                        |
|------------------------------------------------|---------------------------------------------------|
| `java-threads-future-export`                   | Fixed pool, unbounded queue — nothing rejected    |
| `java-threads-producer-consumer-blockingqueue` | Full queue blocks the producer instead of rejecting |

## Project structure

```
java-threads-executor-rejection/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── ExportTask.java
└── README.md
```
