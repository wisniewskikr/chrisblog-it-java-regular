import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class ImportService {

    private static final int TASKS_COUNT = 10;
    // Virtual threads are not pooled, so the limit comes from a Semaphore:
    // at most 4 loads run at once (like a limit of connections to an external system).
    private static final int MAX_CONCURRENT_LOADS = 4;
    private static final int TIMEOUT_SECONDS = 60;

    private final LoadService loadService = new LoadService();
    private final Semaphore externalSystemConnections = new Semaphore(MAX_CONCURRENT_LOADS);

    // Shared by all threads, so it must be thread-safe. A plain int++ would lose updates.
    private final AtomicInteger finishedCount = new AtomicInteger(0);

    public void importAll() throws InterruptedException, ExecutionException {
        // One new virtual thread per task. Virtual threads have no name by default,
        // so the factory names them load-1, load-2, ...
        ThreadFactory factory = Thread.ofVirtual().name("load-", 1).factory();
        try (ExecutorService executor = Executors.newThreadPerTaskExecutor(factory)) {
            List<CompletableFuture<String>> futures = submitAll(executor);
            try {
                List<String> records = collectResults(futures);
                System.out.println("Import finished. Imported records: " + records);
            } catch (TimeoutException e) {
                System.out.println("Import timed out. Cancelling remaining tasks.");
                executor.shutdownNow();
            }
        } // close() waits until every task has finished
    }

    // supplyAsync() must get the executor: without it the task would run
    // on ForkJoinPool.commonPool() — platform threads, not virtual ones.
    // thenApply() runs right after the load, on the same virtual thread.
    private List<CompletableFuture<String>> submitAll(ExecutorService executor) {
        List<CompletableFuture<String>> futures = new ArrayList<>();
        for (int i = 1; i <= TASKS_COUNT; i++) {
            int recordId = i; // lambdas need an effectively final variable
            futures.add(CompletableFuture
                    .supplyAsync(() -> loadWithConnectionLimit(recordId), executor)
                    .thenApply(this::reportProgress));
        }
        return futures;
    }

    // allOf() completes when every task has completed. Then join() on each future
    // returns at once, without blocking. Results come back in submit order.
    private List<String> collectResults(List<CompletableFuture<String>> futures)
            throws InterruptedException, ExecutionException, TimeoutException {
        CompletableFuture<Void> allDone = CompletableFuture.allOf(futures.toArray(new CompletableFuture<?>[0]));
        return allDone
                .thenApply(ignored -> joinAll(futures))
                .get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    }

    private List<String> joinAll(List<CompletableFuture<String>> futures) {
        List<String> records = new ArrayList<>();
        for (CompletableFuture<String> future : futures) {
            records.add(future.join());
        }
        return records;
    }

    // Waiting in acquire() is cheap: a blocked virtual thread does not hold an OS thread.
    private String loadWithConnectionLimit(int recordId) {
        try {
            externalSystemConnections.acquire();
        } catch (InterruptedException e) {
            // Restore the interrupt flag; the unchecked exception fails this future.
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Loading Record-" + recordId + " was interrupted", e);
        }
        try {
            return loadService.load(recordId);
        } finally {
            externalSystemConnections.release();
        }
    }

    private String reportProgress(String record) {
        int finished = finishedCount.incrementAndGet();
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] loaded %s. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), record, finished, TASKS_COUNT, percent);
        return record;
    }

}
