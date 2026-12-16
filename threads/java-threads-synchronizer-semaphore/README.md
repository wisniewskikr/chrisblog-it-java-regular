## Goal

Educational project showing how to work with threads in plain Java using **Semaphore**.
Two tasks run on 2 threads, but the semaphore allows only one at a time to use the shared resource. The second message appears about 3 seconds after the first.

## Classes

| Class                | Responsibility                                                                  |
|----------------------|---------------------------------------------------------------------------------|
| `Main`               | Entry point — creates a semaphore with 1 permit, submits 2 tasks                |
| `HelloWorldRunnable` | Takes a permit, prints a message, holds the permit for 3 seconds, releases it   |

## Key concepts

| Concept                           | Where                | Why                                                              |
|-----------------------------------|----------------------|------------------------------------------------------------------|
| `new Semaphore(1)`                | `Main`               | Only 1 thread at a time may hold a permit                        |
| `semaphore.acquire()`             | `HelloWorldRunnable` | Takes a permit; blocks if none is free                           |
| `semaphore.release()` in `finally`| `HelloWorldRunnable` | Always returns the permit, even on error                         |
| `Executors.newFixedThreadPool(2)` | `Main`               | Pool of 2 threads — both start, but one has to wait for a permit |
| `executor.shutdown()`             | `Main`               | Stops accepting new tasks; submitted ones still run              |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Second line appears ~3 seconds after the first:

```
Hello World, pool-1-thread-1
Hello World, pool-1-thread-2
```

## Project structure

```
java-threads-synchronizer-semaphore/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── HelloWorldRunnable.java
└── README.md
```
