## Goal

Educational project showing how to build a **pipeline of steps** with `CompletableFuture` in plain Java.
Two values are loaded in parallel, merged, processed and saved: **load → merge → process → save**.
The main thread only builds the chain and waits for the final result.

Companion of `java-threads-completablefuture-supplyasync`. The difference: there one task returns one value; here each step starts when the previous one finishes.

## Classes

| Class            | Responsibility                                                          |
|------------------|-------------------------------------------------------------------------|
| `Main`           | Entry point — builds the pipeline, waits for the result                 |
| `RecordPipeline` | Steps of the pipeline: `load()` and `save()` are async, `merge()` and `process()` are plain methods |

## Key concepts

| Concept                       | Where  | Why                                                                       |
|-------------------------------|--------|---------------------------------------------------------------------------|
| `supplyAsync(task, executor)` | `RecordPipeline` | Starts an async step that returns a value                       |
| `thenCombine(other, fn)`      | `Main` | Waits for **2 independent** futures, merges both results into one         |
| `thenApply(fn)`               | `Main` | Transforms the value: `T → U` (like `map`)                                |
| `thenCompose(fn)`             | `Main` | Starts the next **async** step: `T → CompletableFuture<U>` (like `flatMap`) |
| `join()`                      | `Main` | Waits for the end of the whole chain                                      |

## thenApply vs thenCompose vs thenCombine

| Method        | Function returns         | Result                       | Use when                                   |
|---------------|--------------------------|------------------------------|--------------------------------------------|
| `thenApply`   | `U`                      | `CompletableFuture<U>`       | Next step is a plain calculation           |
| `thenCompose` | `CompletableFuture<U>`   | `CompletableFuture<U>`       | Next step is another async task            |
| `thenCombine` | `U` from 2 values        | `CompletableFuture<U>`       | Two independent tasks must both finish     |

Rule: `thenApply(pipeline::save)` would give `CompletableFuture<CompletableFuture<String>>` — `thenCompose` flattens it.

## Which thread runs a step

| Method              | Thread                                                         |
|---------------------|----------------------------------------------------------------|
| `thenApply(fn)`     | The thread that completed the previous step (or the caller, if already done) |
| `thenApplyAsync(fn, executor)` | A thread from the given executor                    |

In the output `merge` and `process` run in `pool-1-thread-2` — the thread that finished the last `load`.

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Thread names may differ between runs:

```
main: pipeline built, waiting
pool-1-thread-1: load name = John
pool-1-thread-2: load surname = Smith
pool-1-thread-2: merge
pool-1-thread-2: process
pool-1-thread-1: save JOHN SMITH
main: Saved: JOHN SMITH
```

## Related projects

| Project                                      | Difference                                      |
|----------------------------------------------|-------------------------------------------------|
| `java-threads-completablefuture-supplyasync` | One step, no chain                              |
| `java-threads-completablefuture-exception`   | Similar chain with an error in the middle       |

## Project structure

```
java-threads-completablefuture-chain/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   └── RecordPipeline.java
└── README.md
```
