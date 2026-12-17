## Goal

Educational project showing a **deadlock** in plain Java.
Two threads transfer money between accounts A and B. Each thread locks its "from" account first, then the "to" account — in **opposite order**. Each one holds the lock the other needs, so both wait forever.

## Classes

| Class              | Responsibility                                                                   |
|--------------------|----------------------------------------------------------------------------------|
| `Main`             | Entry point — starts 2 transfers, waits 2 s, prints which thread waits for which |
| `Account`          | Bank account — name and balance                                                  |
| `TransferRunnable` | Locks `from`, then `to`, moves the money                                         |

## Key concepts

| Concept                              | Where              | Why                                                               |
|--------------------------------------|--------------------|-------------------------------------------------------------------|
| Nested `synchronized`                | `TransferRunnable` | Thread holds one lock and waits for a second one                  |
| Opposite lock order                  | `Main`             | `A → B` and `B → A` — the cause of the deadlock                   |
| `Thread.sleep(100)` between locks    | `TransferRunnable` | Makes the deadlock happen on every run                            |
| `join(2000)` + `isAlive()`           | `Main`             | Waits max 2 s instead of hanging forever                          |
| `ThreadMXBean.findDeadlockedThreads()` | `Main`           | JVM finds threads blocked on each other                           |
| `setDaemon(true)`                    | `Main`             | JVM can exit although the threads are still stuck                 |

## How it happens

| Step | Thread `transfer-A-to-B` | Thread `transfer-B-to-A` |
|------|--------------------------|--------------------------|
| 1    | locks `A`                | locks `B`                |
| 2    | waits for `B`            | waits for `A`            |
| 3    | waits forever            | waits forever            |

## Deadlock - 4 conditions

A deadlock needs all 4. Break any one — no deadlock.

| Condition         | Meaning                                              | In this project                  |
|-------------------|------------------------------------------------------|----------------------------------|
| Mutual exclusion  | Only one thread can hold a lock                      | `synchronized`                   |
| Hold and wait     | Thread holds one lock and waits for another          | Holds `from`, waits for `to`     |
| No preemption     | A lock cannot be taken away from a thread            | `synchronized` cannot time out   |
| Circular wait     | Threads wait in a cycle                              | `A → B` and `B → A`              |

## Things to know

- A deadlocked thread does not use CPU — the program simply stops responding
- `synchronized` has no timeout — once deadlocked, the threads cannot recover
- Find a deadlock in a running app: `jstack <pid>` — it prints `Found one Java-level deadlock`

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

The program stops after 2 s on every run:

```
transfer-A-to-B: locked A, waiting for B
transfer-B-to-A: locked B, waiting for A
main: transfers did not finish in 2 s - deadlock
main: transfer-A-to-B waits for a lock held by transfer-B-to-A
main: transfer-B-to-A waits for a lock held by transfer-A-to-B
```

## Fix

| Project                            | Fix                                      |
|------------------------------------|------------------------------------------|
| `java-threads-deadlock-lock-order` | Fixed lock order — always `A` before `B` |

## Project structure

```
java-threads-deadlock-problem/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Account.java
│   └── TransferRunnable.java
└── README.md
```
