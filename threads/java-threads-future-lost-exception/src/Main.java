import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;

public class Main {

    private static final long WAIT_FOR_TASK_MILLIS = 500;

    public static void main(String[] args) throws InterruptedException {
        // Every pool thread gets the handler, so an error that leaves a thread is printed.
        ThreadFactory factory = Thread.ofPlatform()
                .name("worker-", 1)
                .uncaughtExceptionHandler(new LoggingExceptionHandler())
                .factory();
        ExecutorService executor = Executors.newFixedThreadPool(2, factory);

        submitWithoutGet(executor);
        execute(executor);
        submitWithGet(executor);

        executor.shutdown();
    }

    // submit() wraps the task in a Future. The Future catches the error and keeps it.
    // Nobody calls get(), so the error is lost - even the handler never sees it.
    private static void submitWithoutGet(ExecutorService executor) throws InterruptedException {
        System.out.println("--- 1. submit() without get() ---");
        executor.submit(new SaveRecordRunnable(""));
        Thread.sleep(WAIT_FOR_TASK_MILLIS);
        System.out.println("main: nothing printed - the error is lost");
    }

    // execute() runs the task as is. The error leaves the thread and the handler prints it.
    private static void execute(ExecutorService executor) throws InterruptedException {
        System.out.println("--- 2. execute() ---");
        executor.execute(new SaveRecordRunnable(""));
        Thread.sleep(WAIT_FOR_TASK_MILLIS);
    }

    // The fix for submit(): call get() - it throws the stored error.
    private static void submitWithGet(ExecutorService executor) throws InterruptedException {
        System.out.println("--- 3. submit() with get() ---");
        Future<?> future = executor.submit(new SaveRecordRunnable(""));
        try {
            future.get();
        } catch (ExecutionException e) {
            System.out.println("main: caught " + e.getClass().getSimpleName()
                    + ", cause: " + e.getCause());
        }
    }

}
