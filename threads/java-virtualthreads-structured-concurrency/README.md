## Goal

Educational project showing **structured concurrency** (`StructuredTaskScope`) in plain Java.
A dashboard needs a user and their orders. Both are loaded **in parallel**, each in its own virtual thread, and treated as **one unit**: they succeed together or fail together.

## Classes

| Class              | Responsibility                                                         |
|--------------------|------------------------------------------------------------------------|
| `Main`             | Entry point — loads the dashboard twice: success, then orders fail     |
| `DashboardService` | Forks 2 subtasks in a `StructuredTaskScope`, joins them, builds the result |
| `UserService`      | `findUser()` — takes 1000 ms; prints when cancelled                    |
| `OrderService`     | `findOrders()` — takes 500 ms; can throw an exception                  |
| `Dashboard`        | Record — user and orders                                               |
| `Log`              | Prints time since start                                                |

## Key concepts

| Concept                                    | Where              | Why                                                       |
|--------------------------------------------|--------------------|-----------------------------------------------------------|
| `new StructuredTaskScope.ShutdownOnFailure()` | `DashboardService` | Scope policy: first failure cancels the other subtasks   |
| `scope.fork(task)`                         | `DashboardService` | Starts a subtask in a new virtual thread                  |
| `Subtask<T>`                               | `DashboardService` | Handle to a subtask — `get()` only after `join()`         |
| `scope.join()`                             | `DashboardService` | Waits for all subtasks, or for the first failure          |
| `throwIfFailed()`                          | `DashboardService` | Rethrows the failure as `ExecutionException`              |
| `try-with-resources` on the scope          | `DashboardService` | No subtask outlives the scope — no leaked threads         |
| `InterruptedException` on cancel           | `UserService`      | A cancelled subtask is interrupted                        |

## How it works

| Time    | Run 1 — success              | Run 2 — orders fail                 |
|---------|------------------------------|-------------------------------------|
| 0 ms    | user and orders start        | user and orders start               |
| 500 ms  | orders loaded                | orders fail → **user cancelled**    |
| 1000 ms | user loaded → dashboard ready | —                                  |
| Total   | ~1000 ms (not 1500 ms)       | ~500 ms — no waiting for a useless result |

## ExecutorService vs StructuredTaskScope

| Feature                         | `ExecutorService` + `Future`                    | `StructuredTaskScope`                    |
|---------------------------------|-------------------------------------------------|------------------------------------------|
| One task fails                  | Others keep running — you cancel them by hand   | Others cancelled automatically           |
| Caller interrupted              | Tasks keep running                              | Subtasks cancelled too                   |
| Task lifetime                   | Can outlive the method                          | Ends with the scope (code block)         |
| Thread dump                     | Tasks not linked to the caller                  | Subtasks shown as children of the caller |
| `ScopedValue` in subtasks       | Not visible                                     | Visible — inherited from the caller      |

## Policies

| Java 21 (this project)          | Behaviour                                            |
|---------------------------------|------------------------------------------------------|
| `ShutdownOnFailure`             | All must succeed — first failure cancels the rest    |
| `ShutdownOnSuccess`             | First success wins — the rest are cancelled          |

## Java 25+ API

The API is still a **preview** and changed in Java 25 (JEP 505). The scope is created with a static factory, and policies are called **joiners**:

```java
try (var scope = StructuredTaskScope.open()) {      // default: all must succeed
    Subtask<String> user = scope.fork(userService::findUser);
    Subtask<List<String>> orders = scope.fork(() -> orderService.findOrders(ordersFail));
    scope.join();                                   // throws FailedException on failure
    return new Dashboard(user.get(), orders.get());
}
```

| Java 21                          | Java 25+                                       |
|----------------------------------|------------------------------------------------|
| `new ShutdownOnFailure()`        | `StructuredTaskScope.open()`                   |
| `new ShutdownOnSuccess<T>()`     | `open(Joiner.anySuccessfulResultOrThrow())`    |
| `join().throwIfFailed()`         | `join()` throws `FailedException`              |

## Requirements

* Java 21 with `--enable-preview` — this code uses the Java 21 API and does not compile on Java 25+

## Run

```
javac --release 21 --enable-preview -d bin src/*.java
java --enable-preview -cp bin Main
```

## Example output

Times differ slightly on every run:

```
Run 1 - both subtasks succeed:
[  70 ms] user: loading...
[  75 ms] orders: loading...
[ 628 ms] orders: loaded
[1116 ms] user: loaded
[1193 ms] dashboard ready: Dashboard[user=alice, orders=[book, pen]]

Run 2 - orders fail, user is cancelled:
[   0 ms] user: loading...
[   0 ms] orders: loading...
[ 529 ms] orders: failed
[ 530 ms] user: cancelled - no longer needed
[ 531 ms] dashboard failed: order service unavailable
```

## Related projects

| Project                                  | Difference                                              |
|------------------------------------------|---------------------------------------------------------|
| `java-threads-completablefuture-chain`   | `thenCombine()` — a failure does not cancel the other task |
| `java-threads-future-cancel`             | Cancelling a task by hand with `cancel(true)`           |
| `java-virtualthreads-scopedvalue`        | Context value that subtasks of a scope can read         |

## Project structure

```
java-virtualthreads-structured-concurrency/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── DashboardService.java
│   ├── UserService.java
│   ├── OrderService.java
│   ├── Dashboard.java
│   └── Log.java
└── README.md
```
