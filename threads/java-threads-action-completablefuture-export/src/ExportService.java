import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class ExportService {

    private static final int TASKS_COUNT = 10;
    // Fewer threads than tasks: threads are reused, and at most 4 saves run at once
    // (like a limited pool of database connections).
    private static final int POOL_SIZE = 4;
    private static final int TIMEOUT_SECONDS = 60;

    private final SaveService saveService = new SaveService();

    // Shared by all threads, so it must be thread-safe. A plain int++ would lose updates.
    private final AtomicInteger finishedCount = new AtomicInteger(0);

    public void export() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(POOL_SIZE);
        try {
            CompletableFuture<?>[] futures = submitAll(executor);
            waitForAll(futures);
        } finally {
            executor.shutdownNow(); // all tasks are done here, or timed out and must be stopped
        }
    }

    // runAsync() starts a task that returns nothing. thenRun() chains the next step:
    // it runs right after the save, without blocking the main thread.
    private CompletableFuture<?>[] submitAll(ExecutorService executor) {
        CompletableFuture<?>[] futures = new CompletableFuture<?>[TASKS_COUNT];
        for (int i = 0; i < TASKS_COUNT; i++) {
            futures[i] = CompletableFuture
                    .runAsync(saveService::save, executor)
                    .thenRun(this::reportProgress);
        }
        return futures;
    }

    // allOf() gives one future that completes when every task has completed.
    private void waitForAll(CompletableFuture<?>[] futures)
            throws InterruptedException, ExecutionException {
        try {
            CompletableFuture.allOf(futures).get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            System.out.println("Export finished.");
        } catch (TimeoutException e) {
            System.out.println("Export timed out. Cancelling remaining tasks.");
        }
    }

    private void reportProgress() {
        int finished = finishedCount.incrementAndGet();
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] finished. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), finished, TASKS_COUNT, percent);
    }

}
