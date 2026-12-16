## Goal

Educational project showing how to work with threads in plain Java using **CyclicBarrier**.
Two tasks work for a random time (up to 1 second) and wait for each other at a barrier. When both arrive, a barrier action runs.

Difference from `java-threads-synchronizer-countdownlatch`: there the main thread waits for workers; here workers wait for each other.

## Classes

| Class                | Responsibility                                                                      |
|----------------------|-------------------------------------------------------------------------------------|
| `Main`               | Entry point — creates a barrier for 2 parties with a barrier action, submits 2 tasks |
| `HelloWorldRunnable` | Works for a random time, prints a message, waits at the barrier                     |

## Key concepts

| Concept                           | Where                | Why                                                              |
|-----------------------------------|----------------------|------------------------------------------------------------------|
| `new CyclicBarrier(2, action)`    | `Main`               | Barrier for 2 threads; `action` runs once when both arrive       |
| `barrier.await()`                 | `HelloWorldRunnable` | Thread blocks until all parties reach the barrier                |
| `BrokenBarrierException`          | `HelloWorldRunnable` | Thrown when another waiting thread was interrupted or timed out  |
| `Executors.newFixedThreadPool(2)` | `Main`               | Pool of 2 threads — must be at least the number of parties       |
| `executor.shutdown()`             | `Main`               | Stops accepting new tasks; submitted ones still run              |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Barrier action always comes last:

```
pool-1-thread-1 is working...
pool-1-thread-2 is working...
Hello World, pool-1-thread-1
Hello World, pool-1-thread-2
All threads have reached the barrier and can proceed.
```

## Project structure

```
java-threads-synchronizer-cyclicbarrier/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── HelloWorldRunnable.java
└── README.md
```
