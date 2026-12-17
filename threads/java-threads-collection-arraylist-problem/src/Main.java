import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int RECORDS_PER_TASK = 10_000;

    public static void main(String[] args) throws InterruptedException {

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        RecordList records = new RecordList();
        executorService.submit(new AddRecordsRunnable(records, "A", RECORDS_PER_TASK));
        executorService.submit(new AddRecordsRunnable(records, "B", RECORDS_PER_TASK));

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Records      - expected: " + (2 * RECORDS_PER_TASK) + ", actual: " + records.size());
        System.out.println("Null records - expected: 0, actual: " + records.countNulls());

    }
}
