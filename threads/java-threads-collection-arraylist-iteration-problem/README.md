## Goal

Educational project showing why you must not iterate over an `ArrayList` while another thread changes it, in plain Java.
One thread adds 100 subscribers (one every 10 ms). The other sends 10 newsletters (one every 100 ms) — each newsletter iterates over the list. Most newsletters fail with `ConcurrentModificationException`.

## Classes

| Class                    | Responsibility                                              |
|--------------------------|-------------------------------------------------------------|
| `Main`                   | Entry point — submits 2 tasks, prints results               |
| `SubscriberList`         | List of subscribers on an `ArrayList` — not thread-safe     |
| `SubscribeRunnable`      | Adds 100 subscribers, one every 10 ms                       |
| `SendNewsletterRunnable` | Sends 10 newsletters, counts sent and failed                |

## Key concepts

| Concept                              | Where                  | Why                                                     |
|--------------------------------------|------------------------|---------------------------------------------------------|
| `for (String s : subscribers)`       | `SubscriberList`       | Uses an iterator — it checks that the list did not change |
| `modCount`                           | inside `ArrayList`     | Counter of changes; `add()` increases it                |
| `ConcurrentModificationException`    | `SendNewsletterRunnable` | Thrown by the iterator when `modCount` changed        |
| `Thread.sleep(1)` per e-mail         | `SubscriberList`       | Sending takes time — another thread adds meanwhile      |

## How the iterator detects a change

| Step | Sender thread                             | Subscriber thread    |
|------|-------------------------------------------|----------------------|
| 1    | Starts the loop, remembers `modCount = 30` |                     |
| 2    | Sends e-mail 1, 2, 3 …                    | `add()` → `modCount = 31` |
| 3    | `next()` sees `31 ≠ 30` → throws exception |                     |

## Things to know

- The exception is a **fail-fast** signal, not a guarantee — without a lock the iterator may also miss the change and read broken data
- It happens in one thread too: removing an element inside a `for-each` loop throws the same exception
- `Collections.synchronizedList()` does not help on its own — iteration must be in `synchronized (list)`, which blocks writers for the whole loop
- Fix for "many reads, few writes": `CopyOnWriteArrayList`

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
Newsletters sent   - expected: 10, actual: 1
Newsletters failed - expected: 0, actual: 9 (ConcurrentModificationException)
```

## Fix

| Project                                        | Fix                     |
|------------------------------------------------|-------------------------|
| `java-threads-collection-copyonwritearraylist` | `CopyOnWriteArrayList`  |

## Project structure

```
java-threads-collection-arraylist-iteration-problem/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── SubscriberList.java
│   ├── SubscribeRunnable.java
│   └── SendNewsletterRunnable.java
└── README.md
```
