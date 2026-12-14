import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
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

    public void export() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(POOL_SIZE);
        submitAll(executor);
        waitForAll(executor);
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
        saveService.save();
        int finished = finishedCount.incrementAndGet();
        printProgress(finished);
    }

    private void printProgress(int finished) {
        int percent = finished * 100 / TASKS_COUNT;
        System.out.printf("[%s] finished. Progress: %d/%d (%d%%)%n",
                Thread.currentThread().getName(), finished, TASKS_COUNT, percent);
    }

}
