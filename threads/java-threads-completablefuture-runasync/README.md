## Goal

Educational project showing how to work with threads in plain Java using **ExecutorService** and **CompletableFuture.runAsync()**.
Two tasks run in parallel and each prints a message. `runAsync()` returns no result.

Companion of `java-threads-completablefuture-supplyasync`. The difference: `runAsync()` returns nothing (`CompletableFuture<Void>`), `supplyAsync()` returns data (`CompletableFuture<String>`).

## Classes

| Class                | Responsibility                                                                    |
|----------------------|-----------------------------------------------------------------------------------|
| `Main`               | Entry point — creates a pool of 2 threads, starts 2 tasks, waits for both         |
| `HelloWorldRunAsync` | `runAsync(executor)` — starts a task that prints a message with the thread name   |

## Key concepts

| Concept                                     | Where                | Why                                                        |
|---------------------------------------------|----------------------|------------------------------------------------------------|
| `Executors.newFixedThreadPool(2)`           | `Main`               | Pool of 2 reusable threads                                 |
| `CompletableFuture.runAsync(task, executor)` | `HelloWorldRunAsync` | Starts a task with no result on the given pool             |
| `CompletableFuture<Void>`                   | `HelloWorldRunAsync` | Handle to the running task — no value to return            |
| `CompletableFuture.allOf(...)`              | `Main`               | Combines several futures into one                          |
| `join()`                                    | `Main`               | Main thread waits until all tasks finish                   |
| `executor.shutdown()`                       | `Main`               | Closes the pool — without it the JVM would not exit        |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Tasks finish in random order:

```
Hello World, pool-1-thread-2
Hello World, pool-1-thread-1
```

## Project structure

```
java-threads-completablefuture-runasync/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── HelloWorldRunAsync.java
└── README.md
```
