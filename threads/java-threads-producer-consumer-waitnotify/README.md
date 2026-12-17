## Goal

Educational project showing the **producer-consumer** problem solved with `wait()` / `notifyAll()` in plain Java.
A producer puts 10 items into a buffer of 3, a consumer takes them out. The producer is faster — when the buffer is full it waits; when the buffer is empty the consumer waits.

## Classes

| Class      | Responsibility                                                         |
|------------|------------------------------------------------------------------------|
| `Main`     | Entry point — starts producer and consumer, waits for them             |
| `Buffer`   | Hand-written buffer — `put()` waits when full, `take()` waits when empty |
| `Producer` | Puts items 1–10, one every 100 ms (fast)                               |
| `Consumer` | Takes 10 items, one every 300 ms (slow)                                |

## Key concepts

| Concept                  | Where    | Why                                                               |
|--------------------------|----------|-------------------------------------------------------------------|
| `synchronized` methods   | `Buffer` | `wait()` / `notifyAll()` work only while holding the lock          |
| `wait()`                 | `Buffer` | Releases the lock and sleeps until another thread calls `notify`  |
| `notifyAll()`            | `Buffer` | Wakes up all waiting threads after the buffer changes             |
| `while`, not `if`        | `Buffer` | After waking up the condition may be false again — check it again |
| Bounded buffer (3)       | `Main`   | Fast producer cannot fill the memory                              |

## How it works

| Buffer state | Producer `put()`          | Consumer `take()`         |
|--------------|---------------------------|---------------------------|
| Empty        | adds, `notifyAll()`       | `wait()`                  |
| Not full     | adds, `notifyAll()`       | removes, `notifyAll()`    |
| Full         | `wait()`                  | removes, `notifyAll()`    |

## wait / notify - pattern

```java
public synchronized void put(int item) throws InterruptedException {
    while (items.size() == capacity) { // condition in a loop
        wait();                        // releases the lock
    }
    items.add(item);
    notifyAll();                       // state changed - wake up the others
}
```

## Things to know

- `wait()` / `notify()` outside `synchronized` → `IllegalMonitorStateException`
- Always `while`, never `if` — threads can wake up without `notify` (spurious wake-up) or find the condition taken by another thread
- `notifyAll()` is safer than `notify()` — `notify()` may wake up the wrong thread (e.g. another producer), and the right one sleeps forever
- In new code use `BlockingQueue` — same behavior, no hand-written locking

## Requirements

* Java 21 (works with Java 8+)

## Run

```
javac -d bin src/*.java
java -cp bin Main
```

## Example output

Exact order may differ slightly:

```
consumer: buffer empty - waiting
producer: put  1 -> [1]
consumer: took 1 -> []
producer: put  2 -> [2]
producer: put  3 -> [2, 3]
consumer: took 2 -> [3]
producer: put  4 -> [3, 4]
producer: put  5 -> [3, 4, 5]
producer: buffer full - waiting
consumer: took 3 -> [4, 5]
producer: put  6 -> [4, 5, 6]
producer: buffer full - waiting
...
consumer: took 10 -> []
main: all 10 items produced and consumed
```

## Related projects

| Project                                         | Difference                                  |
|-------------------------------------------------|---------------------------------------------|
| `java-threads-producer-consumer-blockingqueue`  | Same scenario, ready-made `BlockingQueue`   |

## Project structure

```
java-threads-producer-consumer-waitnotify/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Buffer.java
│   ├── Producer.java
│   └── Consumer.java
└── README.md
```
