## Goal

Educational project showing how to share a map between threads with `ConcurrentHashMap` in plain Java.
The same word counter as `java-threads-collection-hashmap-problem` — 2 threads, 10 000 words each — but the map is a `ConcurrentHashMap` and each word is added with `merge()`. The result is always correct.

## Classes

| Class                | Responsibility                                                     |
|----------------------|--------------------------------------------------------------------|
| `Main`               | Entry point — creates the words, submits 2 tasks, prints results   |
| `WordCounter`        | Word counter on a `ConcurrentHashMap` — thread-safe                |
| `CountWordsRunnable` | Adds every word from the list to the counter                       |

## Key concepts

| Concept                         | Where         | Why                                                         |
|---------------------------------|---------------|-------------------------------------------------------------|
| `ConcurrentHashMap`             | `WordCounter` | Many threads can read and write at once without breaking it |
| `merge(word, 1, Integer::sum)`  | `WordCounter` | Read, add 1, write — in one atomic step                     |

## Atomic methods

| Method                          | What it does                                              |
|---------------------------------|-----------------------------------------------------------|
| `merge(key, value, fn)`         | No key → puts `value`; key exists → puts `fn(old, value)` |
| `compute(key, fn)`              | Puts `fn(key, old)`; `old` is `null` when no key          |
| `computeIfAbsent(key, fn)`      | Puts `fn(key)` only when no key — e.g. lazy cache         |
| `putIfAbsent(key, value)`       | Puts only when no key                                     |

## Atomic vs not atomic

```java
// Not atomic - 2 calls, another thread can write in between
map.put(word, map.getOrDefault(word, 0) + 1);

// Atomic - one call
map.merge(word, 1, Integer::sum);
```

`ConcurrentHashMap` makes **each call** thread-safe, not a sequence of calls.

## Map options for many threads

| Map                               | Thread-safe | Note                                                |
|-----------------------------------|-------------|-----------------------------------------------------|
| `HashMap`                         | No          | Loses entries                                       |
| `Collections.synchronizedMap()`   | Per call    | One lock for the whole map — slow; `get` + `put` still not atomic |
| `ConcurrentHashMap`               | Yes         | Locks only one bucket — fast; atomic `merge()`, `compute()` |

## Things to know

- `ConcurrentHashMap` does not allow `null` keys or values
- `size()` is approximate while other threads are writing
- Iteration does not throw `ConcurrentModificationException` — it may or may not see recent changes
- Keep the function in `compute()` / `merge()` short — the bucket is locked while it runs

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
Distinct words - expected: 1000, actual: 1000
Total count    - expected: 20000, actual: 20000
```

## Related projects

| Project                                   | Difference                          |
|-------------------------------------------|-------------------------------------|
| `java-threads-collection-hashmap-problem` | Same counter on `HashMap` — wrong   |
| `java-threads-lock-atomic`                | Atomic counter for a single value   |

## Project structure

```
java-threads-collection-concurrenthashmap/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── WordCounter.java
│   └── CountWordsRunnable.java
└── README.md
```
