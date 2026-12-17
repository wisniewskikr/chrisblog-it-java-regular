import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

public class ImportService {

    private static final int TASKS_COUNT = 10;
    // Fewer threads than tasks: threads are reused, and at most 4 loads run at once.
    private static final int POOL_SIZE = 4;
    private static final int TIMEOUT_SECONDS = 60;

    private final LoadService loadService = new LoadService();

    // Shared by all threads, so it must be thread-safe. A plain int++ would lose updates.
    private final AtomicInteger finishedCount = new AtomicInteger(0);

    public void importAll() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(POOL_SIZE);
        try {
            List<CompletableFuture<String>> futures = submitAll(executor);
            List<String> records = collectResults(futures);
            System.out.println("Import finished. Imported records: " + records);
        } catch (TimeoutException e) {
            System.out.println("Import timed out. Cancelling remaining tasks.");
        } finally {
            executor.shutdownNow(); // all tasks are done here, or timed out and must be stopped
        }
    }

    // supplyAsync() starts a task that returns a value. thenApply() chains the next step:
    // it receives the loaded record, reports progress and passes the record on.
    private List<CompletableFuture<String>> submitAll(ExecutorService executor) {
        List<CompletableFuture<String>> futures = new ArrayList<>();
        for (int i = 1; i <= TASKS_COUNT; i++) {
            int recordId = i; // lambdas need an effectively final variable
            futures.add(CompletableFuture
                    .supplyAsync(() -> loadService.load(recordId), executor)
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

    private String reportProgress(String record) {
        int finished = finishedCount.incrementAndGet();
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] loaded %s. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), record, finished, TASKS_COUNT, percent);
        return record;
    }

}
