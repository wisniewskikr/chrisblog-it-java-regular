import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        Future<String> goodFuture = executorService.submit(new LoadRecordCallable("john"));
        Future<String> badFuture = executorService.submit(new LoadRecordCallable(""));

        Thread.sleep(500);
        System.out.println("main: both tasks finished, no error seen yet");

        printResult(goodFuture);
        printResult(badFuture);

        executorService.shutdown();

    }

    private static void printResult(Future<String> future) throws InterruptedException {
        try {
            System.out.println("main: " + future.get());
        } catch (ExecutionException e) {
            System.out.println("main: caught " + e.getClass().getSimpleName()
                    + ", cause: " + e.getCause());
        }
    }
}
