## Goal

Educational project showing how to create threads **by hand** in plain Java — no pool, just `new Thread(...)`.
Three steps:
1. `run()` — the task runs in the main thread, no new thread
2. `start()` + `join()` — 2 threads run in parallel, main waits for both
3. Daemon thread — the JVM does not wait for it at exit

Companion of `java-threads-future-runnable`. The difference: here threads are created by hand; there they come from a pool (`ExecutorService`).

## Classes

| Class                | Responsibility                                                   |
|----------------------|------------------------------------------------------------------|
| `Main`               | Entry point — runs the 3 steps                                   |
| `PrintStepsRunnable` | Prints 3 steps with the thread name, 200 ms apart                |
| `HeartbeatRunnable`  | Prints "beat" every 300 ms, forever — used as a daemon thread    |

## Key concepts

| Concept                       | Where  | Why                                                               |
|-------------------------------|--------|-------------------------------------------------------------------|
| `new Thread(runnable, name)`  | `Main` | Creates a thread object — nothing runs yet                        |
| `thread.run()`                | `Main` | Plain method call — runs in the **calling** thread                |
| `thread.start()`              | `Main` | Creates a new OS thread, which then calls `run()`                 |
| `thread.join()`               | `Main` | Calling thread waits until the thread ends                        |
| `thread.setDaemon(true)`      | `Main` | JVM exits without waiting for it; must be set before `start()`    |

## start() vs run()

| Call      | New thread | Where the code runs | Main thread                     |
|-----------|------------|---------------------|---------------------------------|
| `run()`   | No         | Calling thread      | Blocked until `run()` returns   |
| `start()` | Yes        | New thread          | Continues at once               |

Rule: always call `start()`. Calling `run()` is a common mistake — the code works, but not in parallel.

## Daemon vs user thread

| Thread          | JVM at exit                       | Typical use                     |
|-----------------|-----------------------------------|---------------------------------|
| User (default)  | Waits until it ends               | Business work                   |
| Daemon          | Stops it at once — no `finally`   | Background helpers, heartbeats  |

## By hand vs pool

| Feature             | `new Thread(...)`                 | `ExecutorService`                    |
|---------------------|-----------------------------------|--------------------------------------|
| Thread reuse        | No — one thread per task          | Yes — a few threads, many tasks      |
| Result / error      | None — `run()` returns `void`     | `Future` — `get()` gives both        |
| Limit of threads    | None                              | Pool size                            |
| Use in real code    | Rarely                            | Default choice                       |

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Workers finish in random order:

```
--- 1. run() ---
main: step 1
main: step 2
main: step 3
main: run() returned - everything ran in main
--- 2. start() + join() ---
main: both started, main keeps going
worker-1: step 1
worker-2: step 1
worker-1: step 2
worker-2: step 2
worker-2: step 3
worker-1: step 3
main: both joined - workers finished
--- 3. daemon ---
heartbeat: beat
heartbeat: beat
heartbeat: beat
heartbeat: beat
main: ends - JVM exits, daemon is stopped
```

## Related projects

| Project                         | Difference                                   |
|---------------------------------|----------------------------------------------|
| `java-threads-future-runnable`  | Same idea, threads come from a pool          |
| `java-threads-visibility-problem` | Threads started by hand, sharing a flag    |

## Project structure

```
java-threads-thread-basics/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── PrintStepsRunnable.java
│   └── HeartbeatRunnable.java
└── README.md
```
