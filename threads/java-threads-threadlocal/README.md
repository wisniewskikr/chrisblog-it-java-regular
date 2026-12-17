## Goal

Educational project showing `ThreadLocal` in plain Java.
A login filter puts the current user in a `ThreadLocal`; code deep in the call chain reads it without a parameter.
In a thread pool the value **leaks** to the next request unless it is removed.

## Classes

| Class            | Responsibility                                                             |
|------------------|----------------------------------------------------------------------------|
| `Main`           | Entry point — runs 3 parts: two threads, pool without and with clean-up    |
| `Request`        | Record — request id and user (`null` = anonymous)                          |
| `UserContext`    | Holds the current user in a `ThreadLocal` — `set()`, `get()`, `clear()`    |
| `RequestHandler` | Sets the user (like a login filter), calls the service, optionally clears  |
| `OrderService`   | Prints the order with the user read from `UserContext`                     |

## Key concepts

| Concept                       | Where            | Why                                                       |
|-------------------------------|------------------|-----------------------------------------------------------|
| `ThreadLocal<String>`         | `UserContext`    | One variable, a separate value in each thread             |
| `set()` / `get()`             | `UserContext`    | Write / read the value of the current thread              |
| `remove()` in `finally`       | `RequestHandler` | Clears the value before the thread goes back to the pool  |
| `newFixedThreadPool(1)`       | `Main`           | The same thread handles every request — shows the leak    |

## How the leak happens

| Request | User      | Without `remove()`      | With `remove()`         |
|---------|-----------|-------------------------|-------------------------|
| 1       | alice     | alice                   | alice                   |
| 2       | anonymous | **alice** — leaked      | anonymous               |
| 3       | bob       | bob                     | bob                     |
| 4       | anonymous | **bob** — leaked        | anonymous               |

Pool threads live long and are reused. A value left in a `ThreadLocal` stays for the next task:
- **Security bug** — an anonymous request acts as another user
- **Memory leak** — large objects (or class loaders in app servers) are never freed

## Typical uses

| Use                         | Example                                         |
|-----------------------------|-------------------------------------------------|
| Request context             | Current user, request id for logs (MDC)         |
| Transaction / session       | Spring `@Transactional`, Hibernate session      |
| Non-thread-safe objects     | `SimpleDateFormat` — one copy per thread        |

## Things to know

- Always `remove()` in `finally` when using a thread pool
- `InheritableThreadLocal` — child thread gets a copy of the parent's value at creation
- Virtual threads support `ThreadLocal`, but with millions of threads millions of copies cost memory — prefer `ScopedValue`
- `ThreadLocal.withInitial(() -> value)` — default value instead of `null`

## Requirements

* Java 21 (`record` and `ExecutorService.close()`; Java 16+ / 19+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Order in part 1 may differ:

```
Part 1 - two threads, each with its own value:
  [thread-B] request 2: order placed by bob
  [thread-A] request 1: order placed by alice
Part 2 - pool of 1 thread, no remove() - value leaks to the next request:
  [pool-1-thread-1] request 1: order placed by alice
  [pool-1-thread-1] request 2: order placed by alice
  [pool-1-thread-1] request 3: order placed by bob
  [pool-1-thread-1] request 4: order placed by bob
Part 3 - pool of 1 thread, remove() in finally - no leak:
  [pool-2-thread-1] request 1: order placed by alice
  [pool-2-thread-1] request 2: order placed by anonymous
  [pool-2-thread-1] request 3: order placed by bob
  [pool-2-thread-1] request 4: order placed by anonymous
```

## Related projects

| Project                           | Difference                                            |
|-----------------------------------|-------------------------------------------------------|
| `java-virtualthreads-scopedvalue` | Same requests — immutable value bound to a scope, no leak possible |

## Project structure

```
java-threads-threadlocal/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Request.java
│   ├── UserContext.java
│   ├── RequestHandler.java
│   └── OrderService.java
└── README.md
```
