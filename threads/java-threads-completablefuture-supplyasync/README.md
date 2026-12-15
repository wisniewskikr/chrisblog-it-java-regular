## Goal

Educational project showing how to work with threads in plain Java using **ExecutorService** and **CompletableFuture.supplyAsync()**.
Two tasks run in parallel and each returns a message. The main thread prints both results.

Companion of `java-threads-completablefuture-runasync`. The difference: `runAsync()` returns nothing (`CompletableFuture<Void>`), `supplyAsync()` returns data (`CompletableFuture<String>`).

## Classes

| Class                   | Responsibility                                                                 |
|-------------------------|--------------------------------------------------------------------------------|
| `Main`                  | Entry point — creates a pool of 2 threads, starts 2 tasks, prints their results |
| `HelloWorldSupplyAsync` | `supplyAsync(executor)` — starts a task that returns a message with the thread name |

## Key concepts

| Concept                                        | Where                   | Why                                                      |
|------------------------------------------------|-------------------------|----------------------------------------------------------|
| `Executors.newFixedThreadPool(2)`              | `Main`                  | Pool of 2 reusable threads                               |
| `CompletableFuture.supplyAsync(task, executor)` | `HelloWorldSupplyAsync` | Starts a task that returns a value on the given pool     |
| `CompletableFuture<String>`                    | `HelloWorldSupplyAsync` | Handle to the running task and its future result         |
| `CompletableFuture.allOf(...)` + `join()`      | `Main`                  | Main thread waits until all tasks finish                 |
| `get()`                                        | `Main`                  | Returns the task result (already done — no waiting)      |
| `executor.shutdown()`                          | `Main`                  | Closes the pool — without it the JVM would not exit      |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Results are printed in submit order:

```
Hello World, pool-1-thread-1
Hello World, pool-1-thread-2
```

## Project structure

```
java-threads-completablefuture-supplyasync/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── HelloWorldSupplyAsync.java
└── README.md
```
