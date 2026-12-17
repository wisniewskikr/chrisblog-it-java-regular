## Goal

Educational project showing why `HashSet` must not be shared between threads in plain Java.
Two threads count unique users from the same 10 000 visits (`user-0` … `user-999`, 10 times each) in one `HashSet`. The set ends up with duplicates or lost users — a set that is not a set any more.

## Classes

| Class              | Responsibility                                                  |
|--------------------|-----------------------------------------------------------------|
| `Main`             | Entry point — creates the visits, submits 2 tasks, prints results |
| `UniqueUsers`      | Set of unique users on a `HashSet` — not thread-safe            |
| `AddUsersRunnable` | Adds every user from the list to the set                        |

## Key concepts

| Concept                    | Where         | Why                                                        |
|----------------------------|---------------|------------------------------------------------------------|
| `HashSet` = `HashMap` inside | `UniqueUsers` | `add(user)` is `map.put(user, PRESENT)` — same problems as `HashMap` |
| `HashSet` resize           | `UniqueUsers` | 2 threads resizing at once can lose or duplicate entries   |
| Shared `UniqueUsers` instance | `Main`     | Both threads change the same set                           |

## What goes wrong

| Problem          | Cause                                                          | Effect                       |
|------------------|----------------------------------------------------------------|------------------------------|
| Duplicates       | 2 threads add the same user to an empty bucket at the same time | Unique users > 1 000        |
| Lost users       | 2 threads resize the table at the same time                    | Missing users > 0            |
| Wrong `size()`   | `size++` inside `HashMap` is not atomic                        | Unique users ≠ real count    |

## Things to know

- `HashSet` gives no guarantee with many threads — any result is possible
- `Collections.synchronizedSet()` is thread-safe per call — but iteration needs `synchronized (set)`
- `add()` returns `false` when the element was already there — use it instead of `contains()` + `add()`
- Fix: `ConcurrentHashMap.newKeySet()`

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
Unique users  - expected: 1000, actual: 1096
Missing users - expected: 0, actual: 0
```

Note: sometimes the result is correct — e.g. when one thread finishes before the other starts. Run it a few times.

## Fix

| Project                                 | Fix                              |
|-----------------------------------------|----------------------------------|
| `java-threads-collection-concurrentset` | `ConcurrentHashMap.newKeySet()`  |

## Project structure

```
java-threads-collection-hashset-problem/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── UniqueUsers.java
│   └── AddUsersRunnable.java
└── README.md
```
