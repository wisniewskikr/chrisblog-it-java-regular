## Goal

Educational project showing why `HashMap` must not be shared between threads in plain Java.
Two threads count the same 10 000 words (`word-0` … `word-999`, 10 times each) in one `HashMap`. Counts are lost, and the map itself can break — even its `size()` can be wrong.

## Classes

| Class                | Responsibility                                                     |
|----------------------|--------------------------------------------------------------------|
| `Main`               | Entry point — creates the words, submits 2 tasks, prints results   |
| `WordCounter`        | Word counter on a `HashMap` — not thread-safe                      |
| `CountWordsRunnable` | Adds every word from the list to the counter                       |

## Key concepts

| Concept                            | Where         | Why                                                        |
|------------------------------------|---------------|------------------------------------------------------------|
| `put(word, getOrDefault(...) + 1)` | `WordCounter` | Read and write are 2 steps — race condition like `count++` |
| `HashMap` resize                   | `WordCounter` | 2 threads resizing at once can lose or duplicate entries   |
| Shared `WordCounter` instance      | `Main`        | Both threads change the same map                           |

## What goes wrong

| Problem          | Cause                                                          | Effect                          |
|------------------|----------------------------------------------------------------|---------------------------------|
| Lost counts      | 2 threads read `5`, both write `6`                             | Total count < 20 000            |
| Broken structure | 2 threads add entries or resize the table at the same time     | Lost or duplicated entries      |
| Wrong `size()`   | `size++` inside `HashMap` is not atomic either                 | Distinct words ≠ 1 000          |

## Things to know

- `HashMap` gives no guarantee with many threads — any result is possible
- Before Java 8 a concurrent resize could create a loop in a bucket — `get()` ran forever at 100% CPU
- `Collections.synchronizedMap()` is thread-safe per call, but `get` + `put` is still 2 calls — counts can be lost
- Fix: `ConcurrentHashMap` with an atomic method — `merge()`, `compute()`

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
Distinct words - expected: 1000, actual: 1755
Total count    - expected: 20000, actual: 18656
```

Note: sometimes the result is correct — e.g. when one thread finishes before the other starts. Run it a few times.

## Fix

| Project                                     | Fix                              |
|---------------------------------------------|----------------------------------|
| `java-threads-collection-concurrenthashmap` | `ConcurrentHashMap` + `merge()`  |

## Project structure

```
java-threads-collection-hashmap-problem/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── WordCounter.java
│   └── CountWordsRunnable.java
└── README.md
```
