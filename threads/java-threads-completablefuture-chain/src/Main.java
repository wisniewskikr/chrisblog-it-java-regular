import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) {

        ExecutorService executor = Executors.newFixedThreadPool(2);

        RecordPipeline pipeline = new RecordPipeline(executor);

        CompletableFuture<String> name = pipeline.load("name", "John");
        CompletableFuture<String> surname = pipeline.load("surname", "Smith");

        CompletableFuture<String> result = name
                .thenCombine(surname, pipeline::merge)  // 2 independent tasks -> 1 value
                .thenApply(pipeline::process)            // value -> value
                .thenCompose(pipeline::save);            // value -> next async task

        System.out.println("main: pipeline built, waiting");
        System.out.println("main: " + result.join());

        executor.shutdown();

    }
}
