## Goal

Educational project showing how to avoid a **deadlock** with a **fixed lock order** in plain Java.
The same 2 transfers as in `java-threads-deadlock-problem` (`A → B` and `B → A`), but every thread locks the accounts in the same order — by name. No cycle, no deadlock.

## Classes

| Class              | Responsibility                                                       |
|--------------------|----------------------------------------------------------------------|
| `Main`             | Entry point — starts 2 transfers, waits for them, prints balances    |
| `Account`          | Bank account — name and balance                                      |
| `TransferRunnable` | Locks the account with the smaller name first, then moves the money  |

## Key concepts

| Concept                     | Where              | Why                                                       |
|-----------------------------|--------------------|-----------------------------------------------------------|
| Fixed lock order            | `TransferRunnable` | Every thread locks `A` before `B` — no circular wait      |
| `compareTo()` on name       | `TransferRunnable` | Gives one global order for any pair of accounts           |
| `join()`                    | `Main`             | Waits until both transfers finish                         |

## How it works

| Step | Thread `transfer-B-to-A`    | Thread `transfer-A-to-B`     |
|------|-----------------------------|------------------------------|
| 1    | locks `A`                   | wants `A` — waits            |
| 2    | locks `B`, moves 20         | waits                        |
| 3    | unlocks `B`, `A`            | waits                        |
| 4    |                             | locks `A`, `B`, moves 10     |

The second thread waits, but only for a while — never in a cycle.

## Ways to avoid a deadlock

| Way                     | How                                                    | Trade-off                                   |
|-------------------------|--------------------------------------------------------|---------------------------------------------|
| Fixed lock order        | Always lock in the same order (by id, name)            | Simple; needs a global order                |
| `tryLock(timeout)`      | `ReentrantLock` — give up and retry when time runs out | No hanging; more code, retry logic          |
| One lock                | One lock for all accounts                              | Simple; no parallelism                      |
| Avoid nested locks      | Never hold one lock while taking another               | Best when possible                          |

## tryLock - pattern

```java
if (from.lock.tryLock(1, TimeUnit.SECONDS)) {
    try {
        if (to.lock.tryLock(1, TimeUnit.SECONDS)) {
            try {
                // transfer
            } finally {
                to.lock.unlock();
            }
        } // else: release everything and retry later
    } finally {
        from.lock.unlock();
    }
}
```

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

The order of transfers may change, the result is always the same:

```
transfer-B-to-A: locked A, waiting for B
transfer-B-to-A: transferred 20
transfer-A-to-B: locked A, waiting for B
transfer-A-to-B: transferred 10
main: both transfers finished
main: A = 110, B = 90
```

## Related projects

| Project                              | Difference                                       |
|--------------------------------------|--------------------------------------------------|
| `java-threads-deadlock-problem`      | Opposite lock order — program hangs              |
| `java-threads-lock-reentrantlock`    | `tryLock()` with a timeout                       |

## Project structure

```
java-threads-deadlock-lock-order/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Account.java
│   └── TransferRunnable.java
└── README.md
```
