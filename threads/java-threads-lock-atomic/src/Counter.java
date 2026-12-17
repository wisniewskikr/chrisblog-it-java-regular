import java.util.concurrent.atomic.AtomicInteger;

public class Counter {

    private final AtomicInteger count = new AtomicInteger(0);

    // Thread-safe without a lock: incrementAndGet() reads, adds 1 and writes as one atomic step
    public void increment() {
        count.incrementAndGet();
    }

    public int getCount() {
        return count.get();
    }

}
