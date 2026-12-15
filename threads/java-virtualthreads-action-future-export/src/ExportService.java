import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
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

    public void export() throws InterruptedException {
        // One new virtual thread per task. Virtual threads have no name by default,
        // so the factory names them save-1, save-2, ...
        ThreadFactory factory = Thread.ofVirtual().name("save-", 1).factory();
        try (ExecutorService executor = Executors.newThreadPerTaskExecutor(factory)) {
            submitAll(executor);
            waitForAll(executor);
        } // close() waits until every task has finished
    }

    private void submitAll(ExecutorService executor) {
        for (int i = 0; i < TASKS_COUNT; i++) {
            executor.submit(this::saveAndReportProgress);
        }
    }

    private void waitForAll(ExecutorService executor) throws InterruptedException {
        executor.shutdown(); // no new tasks accepted, already submitted ones keep running
        if (executor.awaitTermination(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            System.out.println("Export finished.");
        } else {
            System.out.println("Export timed out. Cancelling remaining tasks.");
            executor.shutdownNow();
        }
    }

    private void saveAndReportProgress() {
        try {
            saveWithConnectionLimit();
        } catch (InterruptedException e) {
            // Restore the interrupt flag so the caller knows the thread was interrupted.
            Thread.currentThread().interrupt();
            return;
        }
        int finished = finishedCount.incrementAndGet();
        printProgress(finished);
    }

    // Waiting in acquire() is cheap: a blocked virtual thread does not hold an OS thread.
    private void saveWithConnectionLimit() throws InterruptedException {
        databaseConnections.acquire();
        try {
            saveService.save();
        } finally {
            databaseConnections.release();
        }
    }

    private void printProgress(int finished) {
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] finished. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), finished, TASKS_COUNT, percent);
    }

}
