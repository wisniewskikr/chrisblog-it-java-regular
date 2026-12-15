## Goal

Educational project showing how to work with threads in plain Java using **ExecutorService**, **Callable** and **Future**.
Two tasks run in parallel and each returns a message. The main thread prints both results.

Companion of `java-threads-future-runnable`. The difference: `Runnable` returns nothing, `Callable` returns data (`Future<String>`).

## Classes

| Class                | Responsibility                                                       |
|----------------------|----------------------------------------------------------------------|
| `Main`               | Entry point — creates a pool of 2 threads, submits 2 tasks, prints results |
| `HelloWorldCallable` | `call()` — returns a message with the thread name                    |

## Key concepts

| Concept                           | Where                | Why                                                            |
|-----------------------------------|----------------------|----------------------------------------------------------------|
| `Executors.newFixedThreadPool(2)` | `Main`               | Pool of 2 reusable threads                                     |
| `Callable<String>`                | `HelloWorldCallable` | Task that returns a value and may throw checked exceptions     |
| `executor.submit(callable)`       | `Main`               | Queues a task; gives back a `Future`                           |
| `Future.get()`                    | `Main`               | Waits for the task and returns its result                      |
| `ExecutionException`              | `Main`               | Thrown by `get()` when the task failed — wraps the real cause  |
| `executor.shutdown()`             | `Main`               | Closes the pool — without it the JVM would not exit            |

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
java-threads-future-callable/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── HelloWorldCallable.java
└── README.md
```
