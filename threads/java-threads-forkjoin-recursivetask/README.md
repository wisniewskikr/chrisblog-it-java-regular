## Goal

Educational project showing `ForkJoinPool` and `RecursiveTask` in plain Java.
Sums an array of 50 000 000 numbers: the task splits itself in half until a part is small enough (≤ 1 000 000), then sums the parts in parallel.

## Classes

| Class     | Responsibility                                                                 |
|-----------|--------------------------------------------------------------------------------|
| `Main`    | Entry point — builds the array, sums it sequentially and in parallel, compares |
| `SumTask` | `RecursiveTask<Long>` — splits the range in half or sums it directly           |

## Key concepts

| Concept                        | Where     | Why                                                          |
|--------------------------------|-----------|--------------------------------------------------------------|
| `RecursiveTask<Long>`          | `SumTask` | Task that returns a result (`RecursiveAction` — no result)   |
| `compute()`                    | `SumTask` | Split in half, or sum directly when small enough             |
| `THRESHOLD`                    | `SumTask` | Below it splitting costs more than it gives                  |
| `left.fork()`                  | `SumTask` | Puts the left half in the queue — another thread may take it |
| `right.compute()`              | `SumTask` | Right half in the current thread — no idle waiting           |
| `left.join()`                  | `SumTask` | Waits for the left half's result                             |
| `pool.invoke(task)`            | `Main`    | Starts the root task and waits for the result                |
| `try-with-resources` on pool   | `Main`    | `ForkJoinPool` is `AutoCloseable` since Java 19              |

## How it works

```
             [0 - 50M]
            /         \
     [0 - 25M]       [25M - 50M]
      /     \          /      \
    ...     ...      ...      ...     ← split until ≤ 1M
   [sum]   [sum]    [sum]    [sum]    ← 64 leaf tasks
      \     /          \      /
       + ...             + ...        ← results joined on the way back
```

**Work stealing:** each thread has its own queue of tasks. An idle thread steals tasks from the end of another thread's queue — all cores stay busy.

## Fork / compute / join order

| Code                                         | Result                                                    |
|----------------------------------------------|-----------------------------------------------------------|
| `left.fork(); right.compute(); left.join();` | Good — current thread works on the right half             |
| `left.fork(); right.fork(); left.join(); right.join();` | Works, but the current thread only waits       |
| `left.fork(); left.join(); right.compute();` | Bad — sequential, `join()` waits before right half starts |

## Things to know

- Good for **CPU work** split recursively — sorting, searching, summing large data
- Not for tasks that block (I/O, `sleep`) — use virtual threads for those
- Summing is limited by memory speed — the parallel version is only a bit faster here. Heavier work per element gives a bigger gain
- `parallelStream()` uses the same mechanism, on `ForkJoinPool.commonPool()`
- Default parallelism = number of CPU cores

## Requirements

* Java 21 (works with Java 19+; with Java 7+ without `try-with-resources` on the pool)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Times and thread count depend on the machine:

```
Sequential sum: 1250000025000000 (54 ms)
Parallel sum:   1250000025000000 (45 ms)
Parallelism: 4, leaf tasks: 64, worker threads used: 4
Expected sum:   1250000025000000
```

## Related projects

| Project                                | Difference                                     |
|----------------------------------------|------------------------------------------------|
| `java-threads-action-future-import`    | Fixed list of tasks, no splitting              |
| `java-virtualthreads-action-future-import` | Tasks that wait (I/O), not compute         |

## Project structure

```
java-threads-forkjoin-recursivetask/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── SumTask.java
└── README.md
```
