## Goal

Educational project showing the **producer-consumer** problem solved with `BlockingQueue` in plain Java.
The same scenario as `java-threads-producer-consumer-waitnotify` — 10 items, buffer of 3, fast producer, slow consumer — but the buffer is a ready-made `ArrayBlockingQueue`. No `synchronized`, no `wait()` / `notify()`.

## Classes

| Class      | Responsibility                                               |
|------------|--------------------------------------------------------------|
| `Main`     | Entry point — creates the queue, starts both threads         |
| `Producer` | Puts items 1–10 with `put()`, one every 100 ms (fast)        |
| `Consumer` | Takes 10 items with `take()`, one every 300 ms (slow)        |

## Key concepts

| Concept                      | Where      | Why                                                   |
|------------------------------|------------|-------------------------------------------------------|
| `ArrayBlockingQueue<>(3)`    | `Main`     | Thread-safe queue with a fixed capacity               |
| `put()`                      | `Producer` | Waits while the queue is full                         |
| `take()`                     | `Consumer` | Waits while the queue is empty                        |

## BlockingQueue - methods

| Action  | Waits      | Throws exception | Returns `false` / `null` | Waits max `time`      |
|---------|------------|------------------|--------------------------|-----------------------|
| Insert  | `put(e)`   | `add(e)`         | `offer(e)`               | `offer(e, time, unit)` |
| Remove  | `take()`   | `remove()`       | `poll()`                 | `poll(time, unit)`    |

## Implementations

| Class                   | Capacity              | Note                                             |
|-------------------------|-----------------------|--------------------------------------------------|
| `ArrayBlockingQueue`    | Fixed                 | One lock for put and take                        |
| `LinkedBlockingQueue`   | Optional (default: unlimited) | Separate locks — faster with many threads |
| `PriorityBlockingQueue` | Unlimited             | Items ordered by priority                        |
| `SynchronousQueue`      | 0                     | `put()` waits until another thread calls `take()` |

## Stopping the consumer

Here the consumer knows the number of items (10). When it does not:

| Way          | How                                                                   |
|--------------|-----------------------------------------------------------------------|
| Poison pill  | Producer puts a special value (e.g. `-1`); consumer stops when it sees it |
| Interrupt    | `consumer.interrupt()` — `take()` throws `InterruptedException`        |
| Timeout      | `poll(1, SECONDS)` returns `null` — consumer stops                     |

## Things to know

- Prefer a **bounded** queue — an unlimited one hides a slow consumer until memory runs out
- `ExecutorService` uses a `BlockingQueue` inside — it is a producer-consumer too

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
producer: put  1
consumer: took 1 (0 left)
producer: put  2
producer: put  3
consumer: took 2 (1 left)
producer: put  4
producer: put  5
consumer: took 3 (2 left)
producer: put  6
consumer: took 4 (2 left)
...
consumer: took 10 (0 left)
main: all 10 items produced and consumed
```

## Related projects

| Project                                      | Difference                                 |
|----------------------------------------------|--------------------------------------------|
| `java-threads-producer-consumer-waitnotify`  | Same scenario, hand-written buffer         |

## Project structure

```
java-threads-producer-consumer-blockingqueue/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── Producer.java
│   └── Consumer.java
└── README.md
```
