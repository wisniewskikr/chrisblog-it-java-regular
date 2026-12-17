## Goal

Educational project showing how to share a set between threads with `ConcurrentHashMap.newKeySet()` in plain Java.
The same unique-users counter as `java-threads-collection-hashset-problem` — 2 threads, 10 000 visits each — but the set is backed by a `ConcurrentHashMap`. The result is always correct.

## Classes

| Class              | Responsibility                                                    |
|--------------------|-------------------------------------------------------------------|
| `Main`             | Entry point — creates the visits, submits 2 tasks, prints results |
| `UniqueUsers`      | Set of unique users on `ConcurrentHashMap.newKeySet()` — thread-safe |
| `AddUsersRunnable` | Adds every user from the list to the set                          |

## Key concepts

| Concept                          | Where         | Why                                                        |
|----------------------------------|---------------|------------------------------------------------------------|
| `ConcurrentHashMap.newKeySet()`  | `UniqueUsers` | There is no `ConcurrentHashSet` — this is a `Set` view of a `ConcurrentHashMap` |
| `add()`                          | `UniqueUsers` | One atomic step — locks only one bucket                    |

## Check and add in one step

```java
// Not atomic - 2 calls, both threads can see "not there" and both process the user
if (!users.contains(user)) {
    users.add(user);
    sendWelcomeEmail(user);
}

// Atomic - add() returns true only for the thread that really added it
if (users.add(user)) {
    sendWelcomeEmail(user);
}
```

## Set options for many threads

| Set                               | Thread-safe | Note                                                    |
|-----------------------------------|-------------|---------------------------------------------------------|
| `HashSet`                         | No          | Duplicates and lost entries                             |
| `Collections.synchronizedSet()`   | Per call    | One lock for the whole set; iteration needs `synchronized` |
| `ConcurrentHashMap.newKeySet()`   | Yes         | Locks only one bucket — fast; the default choice        |
| `CopyOnWriteArraySet`             | Yes         | Small sets, many reads, few writes; `contains()` is O(n) |
| `ConcurrentSkipListSet`           | Yes         | Sorted — the thread-safe `TreeSet`                       |

## Things to know

- `null` is not allowed — same rule as `ConcurrentHashMap`
- `size()` is approximate while other threads are writing
- Iteration does not throw `ConcurrentModificationException` — it may or may not see recent changes

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

The result is the same on every run:

```
Unique users  - expected: 1000, actual: 1000
Missing users - expected: 0, actual: 0
```

## Related projects

| Project                                     | Difference                              |
|---------------------------------------------|-----------------------------------------|
| `java-threads-collection-hashset-problem`   | Same counter on `HashSet` — wrong       |
| `java-threads-collection-concurrenthashmap` | The map behind this set — word counter  |

## Project structure

```
java-threads-collection-concurrentset/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── UniqueUsers.java
│   └── AddUsersRunnable.java
└── README.md
```
