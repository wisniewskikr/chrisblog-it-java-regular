import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RecursiveTask;
import java.util.concurrent.atomic.AtomicInteger;

public class SumTask extends RecursiveTask<Long> {

    // Below this size splitting costs more than it gives - sum directly
    private static final int THRESHOLD = 1_000_000;

    // Statistics only - shared by all worker threads, so thread-safe
    private static final AtomicInteger LEAF_TASKS = new AtomicInteger();
    private static final Set<String> WORKER_THREADS = ConcurrentHashMap.newKeySet();

    private final long[] numbers;
    private final int from; // inclusive
    private final int to;   // exclusive

    public SumTask(long[] numbers, int from, int to) {
        this.numbers = numbers;
        this.from = from;
        this.to = to;
    }

    @Override
    protected Long compute() {
        if (to - from <= THRESHOLD) {
            return sumDirectly();
        }
        int middle = (from + to) >>> 1;
        SumTask left = new SumTask(numbers, from, middle);
        SumTask right = new SumTask(numbers, middle, to);

        left.fork();                     // left half goes to the queue - an idle thread may steal it
        long rightSum = right.compute(); // right half in this thread - no need to fork both
        long leftSum = left.join();      // wait for the left half
        return leftSum + rightSum;
    }

    private long sumDirectly() {
        LEAF_TASKS.incrementAndGet();
        WORKER_THREADS.add(Thread.currentThread().getName());
        long sum = 0;
        for (int i = from; i < to; i++) {
            sum += numbers[i];
        }
        return sum;
    }

    public static int leafTasks() {
        return LEAF_TASKS.get();
    }

    public static int workerThreads() {
        return WORKER_THREADS.size();
    }

}
