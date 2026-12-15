import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class ExportService {

    private static final int TASKS_COUNT = 10;
    // Virtual threads are not pooled, so the limit comes from a Semaphore:
    // at most 4 saves run at once (like a limited pool of database connections).
    private static final int MAX_CONCURRENT_SAVES = 4;
    private static final int TIMEOUT_SECONDS = 60;

    private final SaveService saveService = new SaveService();
    private final Semaphore databaseConnections = new Semaphore(MAX_CONCURRENT_SAVES);

    // Shared by all threads, so it must be thread-safe. A plain int++ would lose updates.
    private final AtomicInteger finishedCount = new AtomicInteger(0);

    public void export() throws InterruptedException, ExecutionException {
        // One new virtual thread per task. Virtual threads have no name by default,
        // so the factory names them save-1, save-2, ...
        ThreadFactory factory = Thread.ofVirtual().name("save-", 1).factory();
        try (ExecutorService executor = Executors.newThreadPerTaskExecutor(factory)) {
            CompletableFuture<?>[] futures = submitAll(executor);
            waitForAll(executor, futures);
        } // close() waits until every task has finished
    }

    // runAsync() must get the executor: without it the task would run
    // on ForkJoinPool.commonPool() — platform threads, not virtual ones.
    // thenRun() runs right after the save, on the same virtual thread.
    private CompletableFuture<?>[] submitAll(ExecutorService executor) {
        CompletableFuture<?>[] futures = new CompletableFuture<?>[TASKS_COUNT];
        for (int i = 0; i < TASKS_COUNT; i++) {
            futures[i] = CompletableFuture
                    .runAsync(this::saveWithConnectionLimit, executor)
                    .thenRun(this::reportProgress);
        }
        return futures;
    }

    // allOf() gives one future that completes when every task has completed.
    private void waitForAll(ExecutorService executor, CompletableFuture<?>[] futures)
            throws InterruptedException, ExecutionException {
        try {
            CompletableFuture.allOf(futures).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            System.out.println("Export finished.");
        } catch (TimeoutException e) {
            System.out.println("Export timed out. Cancelling remaining tasks.");
            executor.shutdownNow();
        }
    }

    // Waiting in acquire() is cheap: a blocked virtual thread does not hold an OS thread.
    private void saveWithConnectionLimit() {
        try {
            databaseConnections.acquire();
        } catch (InterruptedException e) {
            // Restore the interrupt flag; the unchecked exception fails this future.
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Save was interrupted", e);
        }
        try {
            saveService.save();
        } finally {
            databaseConnections.release();
        }
    }

    private void reportProgress() {
        int finished = finishedCount.incrementAndGet();
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] finished. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), finished, TASKS_COUNT, percent);
    }

}
