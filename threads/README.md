# Threads

Educational projects showing how to work with threads in plain Java.

## Projects

| Project                                      | Topic                                  | Description                                                          |
|----------------------------------------------|----------------------------------------|----------------------------------------------------------------------|
| `java-threads-future-runnable`               | `ExecutorService`, `Runnable`, `Future` | 2 tasks run in parallel and print messages — no result               |
| `java-threads-future-callable`               | `ExecutorService`, `Callable`, `Future` | 2 tasks run in parallel and return messages                          |
| `java-threads-completablefuture-runasync`    | `CompletableFuture.runAsync()`          | 2 async tasks print messages — no result                             |
| `java-threads-completablefuture-supplyasync` | `CompletableFuture.supplyAsync()`       | 2 async tasks return messages                                        |
| `java-threads-countdownlatch`                | `CountDownLatch`                        | Main thread waits until 2 tasks finish                               |
| `java-threads-cyclicbarrier`                 | `CyclicBarrier`                         | 2 tasks wait for each other at a barrier                             |
| `java-threads-semaphore`                     | `Semaphore`                             | Only 1 of 2 threads may use a shared resource at a time              |
| `java-threads-action-future-export`          | `ExecutorService`, `Runnable`           | Simulated export — 10 records saved in parallel (pool of 4 threads)  |
| `java-threads-action-future-import`          | `ExecutorService`, `Callable`, `Future` | Simulated import — 10 records loaded in parallel, results collected  |
| `java-threads-action-completablefuture-export` | `CompletableFuture.runAsync()`, `allOf()` | Export as above, written with `CompletableFuture`                  |
| `java-threads-action-completablefuture-import` | `CompletableFuture.supplyAsync()`, `allOf()` | Import as above, written with `CompletableFuture`               |
| `java-virtualthreads-action-future-export`   | Virtual threads, `Future`, `Semaphore`  | `action-future-export` with one virtual thread per task, max 4 saves at once |
| `java-virtualthreads-action-future-import`   | Virtual threads, `Future`, `Semaphore`  | `action-future-import` with one virtual thread per task, max 4 loads at once |
| `java-virtualthreads-action-completablefuture-export` | Virtual threads, `CompletableFuture`, `Semaphore` | `action-completablefuture-export` with one virtual thread per task |
| `java-virtualthreads-action-completablefuture-import` | Virtual threads, `CompletableFuture`, `Semaphore` | `action-completablefuture-import` with one virtual thread per task |
| `old`                                        | —                                       | Old projects handling threads                                        |

## Companion projects

| Pair                                            | Difference                                        |
|-------------------------------------------------|---------------------------------------------------|
| `future-runnable` ↔ `future-callable`           | `Runnable` returns nothing, `Callable` returns data |
| `runasync` ↔ `supplyasync`                      | `runAsync()` returns nothing, `supplyAsync()` returns data |
| `action-future-export` ↔ `action-future-import` | Export returns nothing, import returns data       |
| `action-completablefuture-export` ↔ `action-completablefuture-import` | `runAsync()` returns nothing, `supplyAsync()` returns data |
| `action-future-*` ↔ `action-completablefuture-*` | Same scenario: `Future` vs `CompletableFuture`   |
| `java-threads-action-*` ↔ `java-virtualthreads-action-*` | Same scenario: pool of 4 platform threads vs one virtual thread per task + `Semaphore(4)` |
| `countdownlatch` ↔ `cyclicbarrier`              | Latch: main thread waits for workers; barrier: workers wait for each other |

## Future vs CompletableFuture

| Feature               | `Future`                                   | `CompletableFuture`                                      |
|-----------------------|--------------------------------------------|----------------------------------------------------------|
| Since                 | Java 5                                     | Java 8                                                   |
| How to start a task   | `executor.submit(task)`                    | `runAsync(task, executor)` / `supplyAsync(task, executor)` |
| Get the result        | `get()` — blocks the thread                | `get()` / `join()`, or react with a callback without blocking |
| Chain the next steps  | No                                         | Yes — `thenApply()`, `thenAccept()`, `thenCompose()`     |
| Combine many tasks    | No — call `get()` on each one              | Yes — `allOf()`, `anyOf()`, `thenCombine()`              |
| Handle errors         | `ExecutionException` thrown by `get()`     | `exceptionally()`, `handle()` inside the chain           |
| Complete manually     | No                                         | Yes — `complete()`, `completeExceptionally()`            |

In short:
- `Future` — a handle to a running task. You can only wait for its result.
- `CompletableFuture` — a `Future` you can chain, combine and complete. Good for asynchronous pipelines.

### When to use which

| Situation                                                      | Choice                                                        |
|----------------------------------------------------------------|---------------------------------------------------------------|
| Submit tasks and simply wait for their results                 | `Future` is enough (`ExecutorService.submit()` returns `Future`) |
| React to a result without blocking the thread                  | `CompletableFuture`                                           |
| Steps depend on each other (load → process → save)             | `CompletableFuture` (pipeline)                                |
| Combine results of many tasks (`allOf()`, `thenCombine()`)     | `CompletableFuture`                                           |
| Handle errors inside the chain                                 | `CompletableFuture`                                           |

Note: both run tasks in other threads — `CompletableFuture` implements `Future`. In new code `CompletableFuture` is the default choice, even for simple tasks.

## Virtual threads

Lightweight threads managed by the JVM, not by the operating system. Final since **Java 21** (JEP 444; preview in Java 19–20).

| Feature                          | Platform thread (classic)               | Virtual thread                                              |
|----------------------------------|-----------------------------------------|-------------------------------------------------------------|
| Managed by                       | Operating system (1:1 with an OS thread) | JVM                                                        |
| Cost                             | High — ~1 MB stack, slow to create      | Low — a few hundred bytes, created instantly                |
| How many at once                 | Thousands                               | Millions                                                    |
| While waiting (`sleep`, I/O, DB) | Blocks the OS thread                    | JVM unmounts it; the OS thread runs another task            |
| Thread pool                      | Needed — threads are expensive          | Not needed — one new thread per task                        |

### How it works

Virtual threads run on a small pool of platform threads (carrier threads, a `ForkJoinPool`).
When a virtual thread blocks, the JVM takes it off its carrier, and the carrier runs another virtual thread.
When the operation finishes, the virtual thread continues on any free carrier.

### When they help

| Good fit                                              | Poor fit                          |
|-------------------------------------------------------|-----------------------------------|
| Tasks that mostly **wait** (I/O, database, HTTP, `sleep`) | Tasks that mostly **compute** (CPU) |
| A very large number of concurrent tasks               | A few heavy calculations          |

Virtual threads do not make code faster — they let many more waiting tasks run at once.

### How to create them

```java
// Executor: one new virtual thread per task
try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
    executor.submit(task);
} // close() waits for submitted tasks

// Single thread
Thread.startVirtualThread(task);
Thread.ofVirtual().name("worker").start(task);
```

### Things to know

| Topic                  | Platform threads                     | Virtual threads                                                        |
|------------------------|--------------------------------------|------------------------------------------------------------------------|
| Limiting concurrency   | Pool size, e.g. `newFixedThreadPool(4)` | Do not pool them — use a `Semaphore`, e.g. `new Semaphore(4)`        |
| Closing the executor   | `shutdown()` / `shutdownNow()`       | `try-with-resources` — `ExecutorService` is `AutoCloseable` since Java 19 |
| Thread name            | `pool-1-thread-3`                    | Empty by default — print `Thread.currentThread()` or name them with `Thread.ofVirtual().name("export-", 0).factory()` |
| `CompletableFuture`    | `runAsync(task)` uses `ForkJoinPool.commonPool()` | Always pass the executor — `runAsync(task, executor)`, `thenApplyAsync(fn, executor)` — or tasks run on platform threads |

Each project has its own `README.md` with details.
