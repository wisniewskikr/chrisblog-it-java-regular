## Goal

Educational project showing how to iterate over a list while another thread changes it, with `CopyOnWriteArrayList` in plain Java.
The same scenario as `java-threads-collection-arraylist-iteration-problem` — 100 subscribers added, 10 newsletters sent at the same time — but the list is a `CopyOnWriteArrayList`. Every newsletter is sent.

## Classes

| Class                    | Responsibility                                                  |
|--------------------------|-----------------------------------------------------------------|
| `Main`                   | Entry point — submits 2 tasks, prints results                   |
| `SubscriberList`         | List of subscribers on a `CopyOnWriteArrayList` — thread-safe   |
| `SubscribeRunnable`      | Adds 100 subscribers, one every 10 ms                           |
| `SendNewsletterRunnable` | Sends 10 newsletters, counts sent and failed                    |

## Key concepts

| Concept                   | Where            | Why                                                          |
|---------------------------|------------------|--------------------------------------------------------------|
| `CopyOnWriteArrayList`    | `SubscriberList` | Every write creates a new copy of the inner array            |
| Snapshot iterator         | `SubscriberList` | The loop iterates over the array from the moment it started — no `ConcurrentModificationException` |
| No lock while reading     | `SubscriberList` | Readers never wait, and never block writers                  |

## How it works

| Step | Sender thread                                   | Subscriber thread                         |
|------|-------------------------------------------------|-------------------------------------------|
| 1    | Starts the loop on array `[s1 … s30]`           |                                           |
| 2    | Sends e-mail 1, 2, 3 …                          | `add()` copies to a new array `[s1 … s31]` |
| 3    | Continues on the old array `[s1 … s30]`         |                                           |
| 4    | Next newsletter sees `[s1 … s31]`               |                                           |

## When to use

| Good fit                                         | Poor fit                                       |
|--------------------------------------------------|------------------------------------------------|
| Many reads, few writes — listeners, subscribers, config | Many writes — each `add()` copies the whole array |
| Iteration while other threads add or remove      | Large lists that change often                  |

Example: 20 000 `add()` calls in `java-threads-collection-arraylist-problem` would copy the array 20 000 times — use `Collections.synchronizedList()` there.

## Things to know

- The iterator does not see changes made after the loop started
- `iterator.remove()` is not supported — throws `UnsupportedOperationException`
- Compound actions (`contains()` + `add()`) are still 2 calls — use `addIfAbsent()`
- For a set with the same behaviour: `CopyOnWriteArraySet`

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
Newsletters sent   - expected: 10, actual: 10
Newsletters failed - expected: 0, actual: 0 (ConcurrentModificationException)
```

## Related projects

| Project                                              | Difference                                  |
|------------------------------------------------------|---------------------------------------------|
| `java-threads-collection-arraylist-iteration-problem`| Same scenario on `ArrayList` — newsletters fail |
| `java-threads-collection-synchronizedlist`           | Many writes — one lock instead of copying   |

## Project structure

```
java-threads-collection-copyonwritearraylist/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── SubscriberList.java
│   ├── SubscribeRunnable.java
│   └── SendNewsletterRunnable.java
└── README.md
```
