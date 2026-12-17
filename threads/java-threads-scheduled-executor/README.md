## Goal

Educational project showing `ScheduledExecutorService` in plain Java.
A heartbeat task runs **every second**, a reminder task runs **once** after 2 seconds. After 5 seconds the scheduler stops.

## Classes

| Class               | Responsibility                                                    |
|---------------------|-------------------------------------------------------------------|
| `Main`              | Entry point — schedules both tasks, stops the scheduler after 5 s |
| `HeartbeatRunnable` | Prints `heartbeat #n - service is alive`                          |
| `Log`               | Prints time since start and thread name                           |

## Key concepts

| Concept                                        | Where  | Why                                                        |
|------------------------------------------------|--------|------------------------------------------------------------|
| `Executors.newScheduledThreadPool(1)`          | `Main` | Pool that runs tasks later or repeatedly                   |
| `scheduleAtFixedRate(task, 500, 1000, ms)`     | `Main` | First run after 500 ms, then every 1000 ms                 |
| `schedule(task, 2000, ms)`                     | `Main` | One run after 2000 ms                                      |
| `ScheduledFuture.cancel(false)`                | `Main` | Stops the repeated task; a running one may finish          |
| `shutdown()` + `awaitTermination()`            | `Main` | Closes the scheduler — otherwise the JVM never exits       |

## Scheduling methods

| Method                                           | Runs                   | Next run counted from      |
|--------------------------------------------------|------------------------|----------------------------|
| `schedule(task, delay, unit)`                    | Once                   | —                          |
| `scheduleAtFixedRate(task, start, period, unit)` | Repeatedly             | **Start** of previous run  |
| `scheduleWithFixedDelay(task, start, delay, unit)` | Repeatedly           | **End** of previous run    |

Example — task takes 300 ms, period/delay 1000 ms:

| Method                   | Runs start at                 |
|--------------------------|-------------------------------|
| `scheduleAtFixedRate`    | 0, 1000, 2000, 3000 ms        |
| `scheduleWithFixedDelay` | 0, 1300, 2600, 3900 ms        |

## Things to know

- An exception in a repeated task **stops it silently** — no more runs, nothing printed. Catch exceptions inside `run()`
- If a run takes longer than the period, the next one starts late — runs never overlap
- Instead of `Timer` — `Timer` has one thread, and one exception kills all its tasks
- With 1 thread both tasks share it (`pool-1-thread-1`) — a slow task delays the others

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Times differ slightly on every run:

```
[   0 ms] main: scheduler started
[ 581 ms] pool-1-thread-1: heartbeat #1 - service is alive
[1570 ms] pool-1-thread-1: heartbeat #2 - service is alive
[2062 ms] pool-1-thread-1: reminder - runs only once
[2568 ms] pool-1-thread-1: heartbeat #3 - service is alive
[3564 ms] pool-1-thread-1: heartbeat #4 - service is alive
[4572 ms] pool-1-thread-1: heartbeat #5 - service is alive
[5063 ms] main: scheduler stopped
```

## Related projects

| Project                         | Difference                                  |
|---------------------------------|---------------------------------------------|
| `java-threads-future-runnable`  | Task runs once, at once                     |
| `java-threads-future-cancel`    | `cancel(true)` interrupts a running task    |

## Project structure

```
java-threads-scheduled-executor/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── HeartbeatRunnable.java
│   └── Log.java
└── README.md
```
