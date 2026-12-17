import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        RecordPipeline pipeline = new RecordPipeline(executor);

        for (String record : new String[] {"john", ""}) {

            System.out.println("exceptionally() - record '" + record + "'");
            String withFallback = pipeline.run(record)
                    .exceptionally(ex -> "Fallback: UNKNOWN")  // only on error
                    .join();
            System.out.println("  result: " + withFallback);

            System.out.println("handle() - record '" + record + "'");
            String handled = pipeline.run(record)
                    .handle((result, ex) -> ex == null          // always
                            ? result
                            : "Error: " + rootCause(ex).getMessage())
                    .join();
            System.out.println("  result: " + handled);

        }

        System.out.println("join() without handling - record ''");
        try {
            pipeline.run("").join();
        } catch (CompletionException e) {
            System.out.println("  caught " + e.getClass().getSimpleName()
                    + ", cause: " + e.getCause());
        }

        executor.shutdown();

    }

    // Errors inside a chain arrive wrapped in CompletionException
    private static Throwable rootCause(Throwable ex) {
        return ex instanceof CompletionException && ex.getCause() != null ? ex.getCause() : ex;
    }
}
