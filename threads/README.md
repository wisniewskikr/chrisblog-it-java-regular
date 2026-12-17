# Threads

Educational projects showing how to work with threads in plain Java.

## Projects

| Project                                      | Topic                                  | Description                                                          |
|----------------------------------------------|----------------------------------------|----------------------------------------------------------------------|
| `java-threads-future-runnable`               | `ExecutorService`, `Runnable`, `Future` | 2 tasks run in parallel and print messages — no result               |
| `java-threads-future-callable`               | `ExecutorService`, `Callable`, `Future` | 2 tasks run in parallel and return messages                          |
| `java-threads-completablefuture-runasync`    | `CompletableFuture.runAsync()`          | 2 async tasks print messages — no result                             |
| `java-threads-completablefuture-supplyasync` | `CompletableFuture.supplyAsync()`       | 2 async tasks return messages                                        |
| `java-threads-completablefuture-chain`       | `thenCombine()`, `thenApply()`, `thenCompose()` | Pipeline: load → merge → process → save                      |
| `java-threads-completablefuture-exception`   | `exceptionally()`, `handle()`           | Error in the middle of a chain                                       |
| `java-threads-future-exception`              | `ExecutionException`                    | Task throws an exception, `get()` passes it on                       |
| `java-threads-future-cancel`                 | `get(timeout)`, `cancel(true)`, interrupt | Stop a task that takes too long                                    |
| `java-threads-synchronizer-countdownlatch`   | `CountDownLatch`                        | Main thread waits until 2 tasks finish                               |
| `java-threads-synchronizer-cyclicbarrier`    | `CyclicBarrier`                         | 2 tasks wait for each other at a barrier                             |
| `java-threads-synchronizer-semaphore`        | `Semaphore`                             | Only 1 of 2 threads may use a shared resource at a time              |
| `java-threads-future-export`          | `ExecutorService`, `Runnable`           | Simulated export — 10 records saved in parallel (pool of 4 threads)  |
| `java-threads-future-import`          | `ExecutorService`, `Callable`, `Future` | Simulated import — 10 records loaded in parallel, results collected  |
| `java-threads-completablefuture-export` | `CompletableFuture.runAsync()`, `allOf()` | Export as above, written with `CompletableFuture`                  |
| `java-threads-completablefuture-import` | `CompletableFuture.supplyAsync()`, `allOf()` | Import as above, written with `CompletableFuture`               |
| `java-virtualthreads-future-export`   | Virtual threads, `Future`, `Semaphore`  | `future-export` with one virtual thread per task, max 4 saves at once |
| `java-virtualthreads-future-import`   | Virtual threads, `Future`, `Semaphore`  | `future-import` with one virtual thread per task, max 4 loads at once |
| `java-virtualthreads-completablefuture-export` | Virtual threads, `CompletableFuture`, `Semaphore` | `completablefuture-export` with one virtual thread per task |
| `java-virtualthreads-completablefuture-import` | Virtual threads, `CompletableFuture`, `Semaphore` | `completablefuture-import` with one virtual thread per task |
| `java-threads-lock-race-condition`           | `count++` without a lock                | 2 threads increment a counter 10 000 times each — result < 20 000    |
| `java-threads-lock-synchronized`             | `synchronized`                          | The same counter, protected with `synchronized` — result = 20 000    |
| `java-threads-lock-atomic`                   | `AtomicInteger`                         | The same counter, without a lock — result = 20 000                   |
| `java-threads-lock-reentrantlock`            | `ReentrantLock`, `tryLock()`            | The same counter, protected with a lock that can time out — result = 20 000 |
| `java-threads-visibility-problem`            | Plain `boolean` flag                    | Worker thread may never see `running = false` — loop does not stop   |
| `java-threads-visibility-volatile`           | `volatile`                              | The same flag, `volatile` — worker always stops                      |
| `java-threads-deadlock-problem`              | 2 locks taken in opposite order         | Transfers `A → B` and `B → A` hang — deadlock detected after 2 s     |
| `java-threads-deadlock-lock-order`           | Fixed lock order                        | The same transfers, locks always taken in the same order — no deadlock |
| `java-threads-producer-consumer-waitnotify`  | `wait()` / `notifyAll()`                | Hand-written buffer of 3 — fast producer, slow consumer              |
| `java-threads-producer-consumer-blockingqueue` | `BlockingQueue`                       | The same scenario with `ArrayBlockingQueue`                          |
| `java-threads-collection-hashmap-problem`    | `HashMap` used by many threads          | Word counter — counts and entries lost                               |
| `java-threads-collection-concurrenthashmap`  | `ConcurrentHashMap`, `merge()`          | The same word counter — correct result                               |
| `java-threads-collection-arraylist-problem`  | `ArrayList` used by many threads        | 2 threads add 10 000 records each — records lost                     |
| `java-threads-collection-synchronizedlist`   | `Collections.synchronizedList()`        | The same records — always 20 000                                     |
| `java-threads-collection-arraylist-iteration-problem` | Iterating an `ArrayList` while another thread adds | Newsletters to subscribers — `ConcurrentModificationException` |
| `java-threads-collection-copyonwritearraylist` | `CopyOnWriteArrayList`                | The same newsletters — snapshot iterator, all sent                   |
| `java-threads-collection-hashset-problem`    | `HashSet` used by many threads          | Unique users counter — duplicates and lost users                     |
| `java-threads-collection-concurrentset`      | `ConcurrentHashMap.newKeySet()`         | The same unique users counter — correct result                       |
| `java-threads-lock-readwritelock`            | `ReentrantReadWriteLock`                | 3 readers read at once, 1 writer writes alone                        |
| `java-threads-scheduled-executor`            | `ScheduledExecutorService`              | Heartbeat every second, one-time reminder after 2 s                  |
| `java-threads-forkjoin-recursivetask`        | `ForkJoinPool`, `RecursiveTask`         | Sum of 50 000 000 numbers, split recursively                         |
| `java-threads-threadlocal`                   | `ThreadLocal`                           | Current user per thread — leaks in a pool without `remove()`         |
| `java-virtualthreads-scopedvalue`            | `ScopedValue` (preview in Java 21)      | The same current user, bound to a scope — no leak possible           |
| `java-virtualthreads-structured-concurrency` | `StructuredTaskScope` (preview)         | User and orders loaded in parallel — one failure cancels the other   |
| `java-threads-synchronizer-phaser`           | `Phaser`                                | Hikers walk 3 stages — one leaves, one joins on the way              |
| `old`                                        | —                                       | Old projects handling threads                                        |

## Planned projects

| Project                              | Topic                                                  | Description                                                                       | Companion                                    |
|--------------------------------------|--------------------------------------------------------|-----------------------------------------------------------------------------------|----------------------------------------------|
| `java-threads-thread-basics`         | `Thread`, `start()`, `join()`, daemon                  | 2 threads created by hand — `start()` vs `run()`, waiting with `join()`           | `future-runnable` — by hand vs from a pool   |
| `java-threads-future-lost-exception` | `submit()` without `get()`, `UncaughtExceptionHandler` | Task throws an exception, nobody calls `get()` — the error is lost                | `future-exception` — error passed on vs lost |
| `java-threads-executor-rejection`    | `ThreadPoolExecutor`, `RejectedExecutionHandler`       | Bounded queue full — `AbortPolicy` rejects, `CallerRunsPolicy` slows the producer | —                                            |
| `java-virtualthreads-scale`          | `newVirtualThreadPerTaskExecutor()`                    | 10 000 tasks sleep 1 s — pool of 100 threads ~100 s, virtual threads ~1 s         | `virtualthreads-*-export/import` — limit of 4 vs no limit |

## Companion projects

| Pair                                            | Difference                                        |
|-------------------------------------------------|---------------------------------------------------|
| `future-runnable` ↔ `future-callable`           | `Runnable` returns nothing, `Callable` returns data |
| `runasync` ↔ `supplyasync`                      | `runAsync()` returns nothing, `supplyAsync()` returns data |
| `supplyasync` ↔ `completablefuture-chain`       | One step vs a pipeline of steps                   |
| `future-exception` ↔ `completablefuture-exception` | Error from `get()` vs error handled inside the chain |
| `future-exception` ↔ `future-cancel`            | `get()` fails: task threw (`ExecutionException`) vs task too slow (`TimeoutException`) |
| `future-export` ↔ `future-import` | Export returns nothing, import returns data       |
| `completablefuture-export` ↔ `completablefuture-import` | `runAsync()` returns nothing, `supplyAsync()` returns data |
| `future-export/import` ↔ `completablefuture-export/import` | Same scenario: `Future` vs `CompletableFuture`   |
| `java-threads-*-export/import` ↔ `java-virtualthreads-*-export/import` | Same scenario: pool of 4 platform threads vs one virtual thread per task + `Semaphore(4)` |
| `countdownlatch` ↔ `cyclicbarrier`              | Latch: main thread waits for workers; barrier: workers wait for each other |
| `lock-race-condition` ↔ `lock-synchronized`     | Same counter: no lock (increments lost) vs `synchronized` (always 20 000) |
| `lock-synchronized` ↔ `lock-atomic`             | Same counter: lock (`synchronized`) vs no lock (`AtomicInteger`, CAS) |
| `lock-synchronized` ↔ `lock-reentrantlock`      | Same counter: implicit lock vs explicit lock with timeout (`tryLock()`) |
| `visibility-problem` ↔ `visibility-volatile`    | Same flag: plain field (change may be invisible) vs `volatile` (always visible) |
| `visibility-volatile` ↔ `lock-atomic`           | `volatile` gives visibility only; `AtomicInteger` gives visibility and atomicity |
| `deadlock-problem` ↔ `deadlock-lock-order`      | Opposite lock order (hangs) vs fixed order (works) |
| `producer-consumer-waitnotify` ↔ `producer-consumer-blockingqueue` | Hand-written buffer vs ready-made `BlockingQueue` |
| `collection-hashmap-problem` ↔ `collection-concurrenthashmap` | Same counter: entries lost vs always correct |
| `collection-arraylist-problem` ↔ `collection-synchronizedlist` | Same records: lost vs always 20 000 |
| `collection-arraylist-iteration-problem` ↔ `collection-copyonwritearraylist` | Same newsletters: iteration fails vs snapshot iteration |
| `collection-synchronizedlist` ↔ `collection-copyonwritearraylist` | One lock, good for many writes vs copy on write, good for many reads |
| `collection-hashset-problem` ↔ `collection-concurrentset` | Same counter: duplicates vs always correct |
| `collection-concurrenthashmap` ↔ `collection-concurrentset` | Map vs `Set` view of the same `ConcurrentHashMap` |
| `lock-reentrantlock` ↔ `lock-readwritelock`     | One thread at a time vs many readers at once      |
| `threadlocal` ↔ `scopedvalue`                   | Mutable per-thread value vs immutable value bound to a scope |
| `cyclicbarrier` ↔ `phaser`                      | Fixed number of parties vs parties can join and leave |
| `completablefuture-chain` ↔ `structured-concurrency` | Failure does not cancel other tasks vs failure cancels the whole scope |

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

### Thread vs virtual thread

| Term             | What it is                                                                                       |
|------------------|--------------------------------------------------------------------------------------------------|
| Thread           | An independent path of execution — its own stack of method calls, running alongside other code   |
| Platform thread  | Classic Java thread (before Java 21 the only kind). A thin wrapper around one OS thread           |
| Virtual thread   | Also a `java.lang.Thread`, but not tied to an OS thread. The JVM runs many of them on a few OS threads |

Analogy: platform threads are waiters, each assigned to one table — while the kitchen cooks, the waiter just stands and waits.
Virtual threads are orders — a few waiters serve many orders and take the next one while the kitchen cooks.

What stays the same:
- Same class (`Thread`) and same API — `sleep()`, `join()`, `interrupt()`, `ThreadLocal`, `synchronized`
- Same programming style — plain blocking code, no callbacks needed

What differs:

| Feature                          | Platform thread (classic)               | Virtual thread                                              |
|----------------------------------|-----------------------------------------|-------------------------------------------------------------|
| Managed by                       | Operating system (1:1 with an OS thread) | JVM                                                        |
| Cost                             | High — ~1 MB stack, slow to create      | Low — a few hundred bytes, created instantly                |
| How many at once                 | Thousands                               | Millions                                                    |
| While waiting (`sleep`, I/O, DB) | Blocks the OS thread                    | JVM unmounts it; the OS thread runs another task            |
| Thread pool                      | Needed — threads are expensive          | Not needed — one new thread per task                        |
| Daemon                           | Configurable                            | Always daemon — JVM does not wait for them at exit          |
| Priority                         | Configurable                            | Always normal — `setPriority()` has no effect               |
| How to check                     | `thread.isVirtual()` returns `false`    | `thread.isVirtual()` returns `true`                         |

### How it works

Virtual threads run on a small pool of platform threads (carrier threads, a `ForkJoinPool`).
When a virtual thread blocks, the JVM takes it off its carrier, and the carrier runs another virtual thread.
When the operation finishes, the virtual thread continues on any free carrier.

### Pool vs Carrier

A carrier is not a replacement for a pool. It is a platform thread from a pool managed by the JVM.
A virtual thread "gets on" a carrier while it runs code, and "gets off" while it waits.

### When they help

| Good fit                                              | Poor fit                          |
|-------------------------------------------------------|-----------------------------------|
| Tasks that mostly **wait** (I/O, database, HTTP, `sleep`) | Tasks that mostly **compute** (CPU) |
| A very large number of concurrent tasks               | A few heavy calculations          |

Virtual threads do not make code faster — they let many more waiting tasks run at once.

### Virtual Threads - Why for waiting

- A waiting platform thread holds a whole OS thread (~1 MB stack) — so only thousands can exist.
- A waiting virtual thread gets off its carrier (an OS thread), so it does not block it, and costs only a few hundred bytes — so millions can exist.

### Virtual Threads - Why not for computing

- A computing platform thread is time-sliced by the OS (it gets a few milliseconds of CPU, then the OS interrupts it and runs another thread) — so other threads get CPU time too.
- A computing virtual thread never blocks, so it does not get off its carrier (an OS thread) until it ends — when calculations take all carriers (one per core), every other virtual thread in the JVM waits.

For computing use `Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors())`, `ForkJoinPool` or `parallelStream()`.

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

## Semaphore

`java.util.concurrent.Semaphore` is a counter of permits. It limits how many threads may use a resource **at the same time**.

### How it works

| Operation          | What it does                                                    |
|--------------------|-----------------------------------------------------------------|
| `new Semaphore(n)` | Creates a semaphore with `n` permits                            |
| `acquire()`        | Takes a permit; if none is free, the thread **waits**           |
| `release()`        | Returns a permit and wakes up a waiting thread                  |

Analogy: a parking lot with 3 spaces. Entering is `acquire()`, leaving is `release()`. The 4th car waits until someone leaves.

### Example

```java
Semaphore semaphore = new Semaphore(3); // max 3 threads at once

Runnable task = () -> {
    try {
        semaphore.acquire();
        try {
            System.out.println(Thread.currentThread().getName() + " is working");
            Thread.sleep(1000);
        } finally {
            semaphore.release(); // always in finally
        }
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
};

try (var executor = Executors.newFixedThreadPool(10)) {
    for (int i = 0; i < 10; i++) executor.submit(task);
}
```

10 tasks are submitted, but only 3 work at the same time — the rest wait for a permit.

### Semaphore vs lock

In short: a **lock** protects data from being changed at the same time; a **semaphore** limits how many threads use a resource at once.

| Feature           | `Semaphore`                              | `synchronized` / `ReentrantLock`        |
|-------------------|------------------------------------------|-----------------------------------------|
| Threads at once   | N                                        | 1                                       |
| Owner             | None — any thread may call `release()`   | Only the locking thread may unlock      |
| Typical use       | Limit access to a pool of resources      | Protect a critical section              |

`new Semaphore(1)` (binary semaphore) works like a lock, but has no owner.

### Semaphore vs lock - Rule

- **Lock** — "only one at a time, or we break the data"
- **Semaphore** — "at most N at a time, because the resource cannot handle more"

### When to use

- Limit concurrent calls — e.g. max 5 requests to an external API at once
- Pool of resources — connections, licenses
- Virtual threads — there is no pool limiting them, so `Semaphore` is the recommended way to limit concurrency

### Things to know

- Call `release()` in `finally` — otherwise permits leak and the semaphore slowly blocks everything
- `new Semaphore(n, true)` — **fair** mode: permits are given in FIFO order, at the cost of performance

## CountDownLatch

`java.util.concurrent.CountDownLatch` is a counter that counts down. A thread waits until the counter reaches 0.

### Use cases

| Situation           | Count              | How it works                                                                       |
|---------------------|--------------------|------------------------------------------------------------------------------------|
| Application startup | Number of services | Wait until the database, cache and queue are ready, then accept traffic            |
| Import / export     | Number of batches  | 10 batches saved in parallel, then print "Done"                                    |
| Multithreaded tests | `1`                | 100 threads wait on `await()`; the test calls `countDown()` and all start at once — easier to trigger a race condition |

### Example: start signal in a test

```java
CountDownLatch start = new CountDownLatch(1);   // "start" signal
CountDownLatch done  = new CountDownLatch(100); // end of 100 threads

for (int i = 0; i < 100; i++) {
    executor.submit(() -> {
        try {
            start.await();          // every thread waits for the signal
            counter.increment();    // code under test
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            done.countDown();
        }
    });
}

start.countDown();  // all threads start at once
done.await();       // wait until they finish
assertEquals(100, counter.get());
```

## CyclicBarrier

`java.util.concurrent.CyclicBarrier` is a meeting point. N threads wait for each other at `await()`. When the last one arrives, all of them continue.
"Cyclic": after the threads pass, the barrier resets on its own and can be used again.

### Use cases

| Situation                  | Count             | How it works                                                                         |
|----------------------------|-------------------|--------------------------------------------------------------------------------------|
| Calculations in steps      | Number of threads | Each thread computes its part of step 1; nobody starts step 2 until all finish step 1 |
| Split data, merge results  | Number of parts   | 4 threads process 4 parts; the barrier action merges the results                      |
| Multiplayer game           | Number of players | Each round starts only when all players are ready — the same barrier every round      |

### Example: calculations in steps

```java
CyclicBarrier barrier = new CyclicBarrier(3,
        () -> System.out.println("Step done - merge results")); // barrier action

for (int i = 0; i < 3; i++) {
    int part = i;
    executor.submit(() -> {
        try {
            for (int step = 1; step <= 5; step++) {
                compute(part, step);  // each thread computes its part
                barrier.await();      // wait for the others
            }                         // barrier resets - reused in the next step
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (BrokenBarrierException e) {
            // another thread failed or was interrupted while waiting
        }
    });
}
```

3 threads go through 5 steps together — the same barrier is used 5 times.
The barrier action runs once per step (5 times in total), in the last thread that arrives, before the others continue.

### CountDownLatch vs CyclicBarrier

| Feature        | `CountDownLatch`                            | `CyclicBarrier`                               |
|----------------|---------------------------------------------|-----------------------------------------------|
| Who waits      | Main thread waits for workers               | Workers wait for each other                   |
| How to count   | `countDown()` — does not wait               | `await()` — counts and waits                  |
| Reuse          | No — once at 0, stays open                  | Yes — resets after each pass                  |
| Action at end  | No                                          | Yes — optional barrier action                 |

### Things to know

- The thread pool must have at least N threads — otherwise threads wait at the barrier forever (deadlock)
- If one thread is interrupted or times out, the barrier is **broken** — the others get `BrokenBarrierException`

Each project has its own `README.md` with details.
