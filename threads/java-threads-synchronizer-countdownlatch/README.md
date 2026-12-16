## Goal

Educational project showing how to work with threads in plain Java using **CountDownLatch**.
Two tasks run in parallel (each takes 3 seconds). The main thread waits until both finish, then prints its own message.

## Classes

| Class                | Responsibility                                                                     |
|----------------------|------------------------------------------------------------------------------------|
| `Main`               | Entry point — creates a latch with count 2, submits 2 tasks, waits on the latch    |
| `HelloWorldRunnable` | Sleeps 3 seconds, prints a message, decreases the latch count                      |

## Key concepts

| Concept                           | Where                | Why                                                            |
|-----------------------------------|----------------------|----------------------------------------------------------------|
| `new CountDownLatch(2)`           | `Main`               | Counter set to the number of tasks to wait for                 |
| `latch.countDown()`               | `HelloWorldRunnable` | Task signals it is done — count goes down by 1                 |
| `latch.await()`                   | `Main`               | Main thread blocks until count reaches 0                       |
| `Executors.newFixedThreadPool(2)` | `Main`               | Pool of 2 reusable threads                                     |
| `executor.submit(task)`           | `Main`               | Queues a task; a free pool thread picks it up                  |
| `executor.shutdown()`             | `Main`               | Closes the pool — without it the JVM would not exit            |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Main thread message always comes last:

```
Hello World, pool-1-thread-2
Hello World, pool-1-thread-1
Hello World, Main Thread!
```

## Project structure

```
java-threads-synchronizer-countdownlatch/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── HelloWorldRunnable.java
└── README.md
```
