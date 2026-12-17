import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int TASKS_COUNT = 5;
    // 1 thread + queue of 2 = room for 3 tasks. Tasks 4 and 5 do not fit.
    private static final int POOL_SIZE = 1;
    private static final int QUEUE_CAPACITY = 2;
    private static final int TIMEOUT_SECONDS = 30;

    private static long startMillis;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("--- 1. AbortPolicy ---");
        submitAll(createExecutor(new ThreadPoolExecutor.AbortPolicy()));

        System.out.println("--- 2. CallerRunsPolicy ---");
        submitAll(createExecutor(new ThreadPoolExecutor.CallerRunsPolicy()));
    }

    // Executors.newFixedThreadPool() has an unbounded queue - it never rejects, it grows.
    // ThreadPoolExecutor lets us bound the queue and choose what happens when it is full.
    private static ThreadPoolExecutor createExecutor(RejectedExecutionHandler policy) {
        return new ThreadPoolExecutor(
                POOL_SIZE, POOL_SIZE,
                0, TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(QUEUE_CAPACITY),
                policy);
    }

    private static void submitAll(ThreadPoolExecutor executor) throws InterruptedException {
        startMillis = System.currentTimeMillis();
        for (int number = 1; number <= TASKS_COUNT; number++) {
            submit(executor, number);
        }
        executor.shutdown();
        executor.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        System.out.println("main: all done after " + elapsedMillis() + " ms");
    }

    private static void submit(ThreadPoolExecutor executor, int number) {
        try {
            executor.execute(new ExportTask(number));
            System.out.println("main: task " + number + " submitted after " + elapsedMillis() + " ms");
        } catch (RejectedExecutionException e) {
            System.out.println("main: task " + number + " REJECTED - pool and queue are full");
        }
    }

    // Rounded to 100 ms so the output is easy to read.
    private static long elapsedMillis() {
        return (System.currentTimeMillis() - startMillis) / 100 * 100;
    }

}
