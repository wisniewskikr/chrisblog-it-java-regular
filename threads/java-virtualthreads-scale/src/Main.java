import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.IntStream;

public class Main {

    private static final int TASKS_COUNT = 10_000;
    private static final int POOL_SIZE = 100;

    public static void main(String[] args) {
        System.out.println(TASKS_COUNT + " tasks, each sleeps 1 s");

        runAll("Virtual threads (one per task)", Executors.newVirtualThreadPerTaskExecutor());
        runAll("Pool of " + POOL_SIZE + " platform threads", Executors.newFixedThreadPool(POOL_SIZE));
    }

    private static void runAll(String label, ExecutorService executor) {
        System.out.println(label + ": started...");
        long startMillis = System.currentTimeMillis();

        try (executor) { // close() waits until every task has finished
            IntStream.range(0, TASKS_COUNT).forEach(i -> executor.submit(new SleepTask()));
        }

        long seconds = (System.currentTimeMillis() - startMillis) / 1000;
        System.out.println(label + ": finished in " + seconds + " s");
    }

}
