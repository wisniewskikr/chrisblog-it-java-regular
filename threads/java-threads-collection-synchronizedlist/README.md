## Goal

Educational project showing how to share a list between threads with `Collections.synchronizedList()` in plain Java.
The same scenario as `java-threads-collection-arraylist-problem` — 2 threads, 10 000 records each — but the list is wrapped in `Collections.synchronizedList()`. The result is always correct.

## Classes

| Class                | Responsibility                                               |
|----------------------|--------------------------------------------------------------|
| `Main`               | Entry point — submits 2 tasks, prints results                |
| `RecordList`         | List of records on a synchronized list — thread-safe         |
| `AddRecordsRunnable` | Adds 10 000 records (`A-0` … `A-9999`) to the list           |

## Key concepts

| Concept                            | Where                       | Why                                                   |
|------------------------------------|-----------------------------|-------------------------------------------------------|
| `Collections.synchronizedList()`   | `RecordList`                | Every call (`add()`, `get()`, `size()`) takes one lock |
| `synchronized (records) { for … }` | `RecordList.countNulls()`   | Iteration is many calls — lock the whole loop yourself |

## Per call, not per sequence

```java
List<String> list = Collections.synchronizedList(new ArrayList<>());

// Thread-safe - one call
list.add(record);

// Not thread-safe - 2 calls, another thread can add in between
if (!list.contains(record)) {
    list.add(record);
}

// Thread-safe - the whole sequence under the list's lock
synchronized (list) {
    if (!list.contains(record)) {
        list.add(record);
    }
}
```

Iteration is a sequence of calls too — without `synchronized (list)` it can throw `ConcurrentModificationException`.

## List options for many threads

| List                             | Thread-safe | Good for                        | Note                                     |
|----------------------------------|-------------|---------------------------------|------------------------------------------|
| `ArrayList`                      | No          | One thread                      | Loses records                            |
| `Collections.synchronizedList()` | Per call    | Many writes                     | One lock for the whole list; iteration needs `synchronized` |
| `CopyOnWriteArrayList`           | Yes         | Many reads, few writes          | Every write copies the whole array       |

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
Records      - expected: 20000, actual: 20000
Null records - expected: 0, actual: 0
```

## Related projects

| Project                                       | Difference                                     |
|-----------------------------------------------|------------------------------------------------|
| `java-threads-collection-arraylist-problem`   | Same scenario on `ArrayList` — wrong           |
| `java-threads-collection-copyonwritearraylist`| Iteration while another thread adds — no lock needed |
| `java-threads-lock-synchronized`              | Same idea for a single counter                 |

## Project structure

```
java-threads-collection-synchronizedlist/
├── .vscode/settings.json
├── src/
│   ├── Main.java
│   ├── RecordList.java
│   └── AddRecordsRunnable.java
└── README.md
```
