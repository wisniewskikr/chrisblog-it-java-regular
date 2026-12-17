import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class ImportService {

    private static final int TASKS_COUNT = 10;
    // Virtual threads are not pooled, so the limit comes from a Semaphore:
    // at most 4 loads run at once (like a limit of connections to an external system).
    private static final int MAX_CONCURRENT_LOADS = 4;

    private final LoadService loadService = new LoadService();
    private final Semaphore externalSystemConnections = new Semaphore(MAX_CONCURRENT_LOADS);

    // Shared by all threads, so it must be thread-safe. A plain int++ would lose updates.
    private final AtomicInteger finishedCount = new AtomicInteger(0);

    public void importAll() throws InterruptedException, ExecutionException {
        // One new virtual thread per task. Virtual threads have no name by default,
        // so the factory names them load-1, load-2, ...
        ThreadFactory factory = Thread.ofVirtual().name("load-", 1).factory();
        try (ExecutorService executor = Executors.newThreadPerTaskExecutor(factory)) {
            List<Future<String>> futures = submitAll(executor);
            List<String> records = collectResults(futures);
            System.out.println("Import finished. Imported records: " + records);
        } // close() waits until every task has finished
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

    private String loadAndReportProgress(int recordId) throws InterruptedException {
        String record = loadWithConnectionLimit(recordId);
        int finished = finishedCount.incrementAndGet();
        printProgress(record, finished);
        return record;
    }

    // Waiting in acquire() is cheap: a blocked virtual thread does not hold an OS thread.
    private String loadWithConnectionLimit(int recordId) throws InterruptedException {
        externalSystemConnections.acquire();
        try {
            return loadService.load(recordId);
        } finally {
            externalSystemConnections.release();
        }
    }

    private void printProgress(String record, int finished) {
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] loaded %s. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), record, finished, TASKS_COUNT, percent);
    }

}
