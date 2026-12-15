## Goal

Educational project showing how to work with threads in plain Java using **ExecutorService**, **Runnable** and **Future**.
Two tasks run in parallel and each prints a message. The main thread waits for both.

Companion of `java-threads-future-callable`. The difference: `Runnable` returns nothing, `Callable` returns data (`Future<String>`).

## Classes

| Class                | Responsibility                                                         |
|----------------------|------------------------------------------------------------------------|
| `Main`               | Entry point — creates a pool of 2 threads, submits 2 tasks, waits for both |
| `HelloWorldRunnable` | `run()` — prints a message with the thread name                        |

## Key concepts

| Concept                           | Where                | Why                                                            |
|-----------------------------------|----------------------|----------------------------------------------------------------|
| `Executors.newFixedThreadPool(2)` | `Main`               | Pool of 2 reusable threads                                     |
| `Runnable`                        | `HelloWorldRunnable` | Task with no result; cannot throw checked exceptions           |
| `executor.submit(runnable)`       | `Main`               | Queues a task; gives back a `Future<?>`                        |
| `Future.get()`                    | `Main`               | Waits for the task to finish (result is `null`)                |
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

Tasks finish in random order:

```
Hello World, pool-1-thread-1
Hello World, pool-1-thread-2
```

## Project structure

```
java-threads-future-runnable/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── HelloWorldRunnable.java
└── README.md
```
