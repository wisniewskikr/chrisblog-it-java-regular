## Goal

Educational project showing why `ArrayList` must not be shared between threads in plain Java.
Two threads add 10 000 records each to one `ArrayList`. Records are lost, and the list itself can break.

## Classes

| Class                | Responsibility                                               |
|----------------------|--------------------------------------------------------------|
| `Main`               | Entry point — submits 2 tasks, prints results                |
| `RecordList`         | List of records on an `ArrayList` — not thread-safe          |
| `AddRecordsRunnable` | Adds 10 000 records (`A-0` … `A-9999`) to the list           |

## Key concepts

| Concept                       | Where        | Why                                                         |
|-------------------------------|--------------|-------------------------------------------------------------|
| `elementData[size] = e; size++` | `ArrayList.add()` | Write and `size++` are 2 steps — race condition like `count++` |
| `ArrayList` grow              | `ArrayList.add()` | 2 threads copying the array at once can lose records   |
| Shared `RecordList` instance  | `Main`       | Both threads change the same list                           |

## What goes wrong

| Problem                          | Cause                                                       | Effect                       |
|----------------------------------|-------------------------------------------------------------|------------------------------|
| Lost records                     | 2 threads write to the same index, or both do `size++` from the same value | Size < 20 000 |
| `null` in the list               | `size++` done, but the record written to another index      | Null records > 0             |
| `ArrayIndexOutOfBoundsException` | One thread writes past the array that the other has not grown yet | Task fails             |

## Things to know

- `ArrayList` gives no guarantee with many threads — any result is possible
- `submit()` hides an exception inside the `Future` — that is why `AddRecordsRunnable` catches and prints it
- Fix for many writers: `Collections.synchronizedList()`
- Fix for many readers, few writers: `CopyOnWriteArrayList`

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

The result differs on every run:

```
Records      - expected: 20000, actual: 18836
Null records - expected: 0, actual: 0
```

Rarely, a task fails instead:

```
Task B failed: java.lang.ArrayIndexOutOfBoundsException: Index 1234 out of bounds for length 1234
```

Note: sometimes the result is correct — e.g. when one thread finishes before the other starts. Run it a few times.

## Fix

| Project                                    | Fix                              |
|--------------------------------------------|----------------------------------|
| `java-threads-collection-synchronizedlist` | `Collections.synchronizedList()` |

## Project structure

```
java-threads-collection-arraylist-problem/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── RecordList.java
│   └── AddRecordsRunnable.java
└── README.md
```
