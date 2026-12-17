import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int TIMES_PER_THREAD = 10_000;

    public static void main(String[] args) throws InterruptedException {

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        Counter counter = new Counter();
        executorService.submit(new IncrementRunnable(counter, TIMES_PER_THREAD));
        executorService.submit(new IncrementRunnable(counter, TIMES_PER_THREAD));

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Expected: " + (2 * TIMES_PER_THREAD));
        System.out.println("Actual:   " + counter.getCount());

    }
}
