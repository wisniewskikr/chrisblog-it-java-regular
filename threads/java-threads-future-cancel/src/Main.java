import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class Main {
    public static void main(String[] args) throws InterruptedException, ExecutionException {

        ExecutorService executorService = Executors.newFixedThreadPool(1);

        Future<String> future = executorService.submit(new SlowExportCallable());

        try {
            System.out.println("main: " + future.get(1700, TimeUnit.MILLISECONDS));
        } catch (TimeoutException e) {
            System.out.println("main: timeout - cancelling the task");
            future.cancel(true);  // true = interrupt the running thread
        }

        System.out.println("main: isCancelled = " + future.isCancelled() + ", isDone = " + future.isDone());

        try {
            future.get();
        } catch (CancellationException e) {
            System.out.println("main: get() after cancel throws " + e.getClass().getSimpleName());
        }

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.SECONDS);

    }
}
