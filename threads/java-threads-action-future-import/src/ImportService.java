import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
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
            List<Future<String>> futures = submitAll(executor);
            List<String> records = collectResults(futures);
            System.out.println("Import finished. Imported records: " + records);
        } finally {
            shutdown(executor);
        }
    }

    private List<Future<String>> submitAll(ExecutorService executor) {
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 1; i <= TASKS_COUNT; i++) {
            int recordId = i; // lambdas need an effectively final variable
            futures.add(executor.submit(() -> loadAndReportProgress(recordId)));
        }
        return futures;
    }

    // future.get() blocks until the task is done. Results come back in submit order,
    // even though tasks finish in random order.
    private List<String> collectResults(List<Future<String>> futures)
            throws InterruptedException, ExecutionException {
        List<String> records = new ArrayList<>();
        for (Future<String> future : futures) {
            records.add(future.get());
        }
        return records;
    }

    private void shutdown(ExecutorService executor) throws InterruptedException {
        executor.shutdown();
        if (!executor.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
    }

    private String loadAndReportProgress(int recordId) throws InterruptedException {
        String record = loadService.load(recordId);
        int finished = finishedCount.incrementAndGet();
        printProgress(record, finished);
        return record;
    }

    private void printProgress(String record, int finished) {
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] loaded %s. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), record, finished, TASKS_COUNT, percent);
    }

}
