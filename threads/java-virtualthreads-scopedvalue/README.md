## Goal

Educational project showing `ScopedValue` in plain Java — the successor of `ThreadLocal` for virtual threads.
Same scenario as `java-threads-threadlocal`: a login filter binds the current user, code deep in the call chain reads it.
The value exists **only inside a scope** — no `set()`, no `remove()`, nothing can leak.

## Classes

| Class            | Responsibility                                                          |
|------------------|-------------------------------------------------------------------------|
| `Main`           | Entry point — runs 3 parts: two virtual threads, pool, nested scope     |
| `Request`        | Record — request id and user (`null` = anonymous)                       |
| `UserContext`    | Holds the current user in a `ScopedValue`; `get()` returns `anonymous` when not bound |
| `RequestHandler` | Binds the user for the duration of the call; nested binding for admin   |
| `OrderService`   | Prints the order with the user read from `UserContext`                  |

## Key concepts

| Concept                                    | Where            | Why                                                     |
|--------------------------------------------|------------------|---------------------------------------------------------|
| `ScopedValue.newInstance()`                | `UserContext`    | Creates the key — usually a `static final` field        |
| `ScopedValue.where(key, value).run(task)`  | `RequestHandler` | Value is bound only while `task` runs                   |
| `orElse("anonymous")`                      | `UserContext`    | Value when not bound — `get()` would throw `NoSuchElementException` |
| Nested `where(...)`                        | `RequestHandler` | Inner binding hides the outer one; after it ends, the outer one is back |
| `Thread.ofVirtual().name(...).start()`     | `Main`           | Virtual threads — the main use case                     |

## ThreadLocal vs ScopedValue

| Feature              | `ThreadLocal`                          | `ScopedValue`                                    |
|----------------------|----------------------------------------|--------------------------------------------------|
| Change the value     | `set()` at any time                    | No — immutable; rebind in a nested scope         |
| Lifetime             | Until `remove()` or the thread ends    | Until `run()` / `call()` ends                    |
| Leak in a pool       | Yes, without `remove()`                | Not possible                                     |
| Child threads        | Copy with `InheritableThreadLocal`     | Shared with `StructuredTaskScope` subtasks, no copy |
| Cost with millions of virtual threads | One copy per thread   | Cheap — just a binding                           |
| Status               | Since Java 1.2                         | Preview in Java 21–24, final in Java 25 (JEP 506) |

## Things to know

- Read-only by design: data flows one way — from caller to callee
- To return a value from the scope use `ScopedValue.where(key, value).call(() -> result)`
- Good for: current user, request id, transaction — "context" passed through many layers
- Not for: caches or per-thread mutable objects — keep `ThreadLocal` there

## Requirements

* Java 21+ — in Java 21–24 `ScopedValue` is a **preview** feature (`--enable-preview`); final in Java 25

## Run

Java 21 (preview):

```
javac --release 21 --enable-preview -d bin src/*.java
java --enable-preview -cp bin Main
```

Java 25+:

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Order in part 1 may differ:

```
Part 1 - two virtual threads, each with its own value:
  [thread-B] request 2: order placed by bob
  [thread-A] request 1: order placed by alice
Part 2 - pool of 1 thread, no clean-up code - still no leak:
  [pool-1-thread-1] request 1: order placed by alice
  [pool-1-thread-1] request 2: order placed by anonymous
  [pool-1-thread-1] request 3: order placed by bob
  [pool-1-thread-1] request 4: order placed by anonymous
Part 3 - nested scope: admin acts on behalf of alice:
  [main] request 5: order placed by admin
  [main] request 5: order placed by alice
  [main] request 5: order placed by admin
```

## Related projects

| Project                                       | Difference                                         |
|-----------------------------------------------|----------------------------------------------------|
| `java-threads-threadlocal`                    | Same requests — mutable value, leaks without `remove()` |
| `java-virtualthreads-structured-concurrency`  | Subtasks of a `StructuredTaskScope` see the bound value |

## Project structure

```
java-virtualthreads-scopedvalue/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Request.java
│   ├── UserContext.java
│   ├── RequestHandler.java
│   └── OrderService.java
└── README.md
```
