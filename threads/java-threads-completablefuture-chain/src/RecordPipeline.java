import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

public class RecordPipeline {

    private final ExecutorService executor;

    public RecordPipeline(ExecutorService executor) {
        this.executor = executor;
    }

    public CompletableFuture<String> load(String field, String value) {

        return CompletableFuture.supplyAsync(() -> {
            sleep(500);
            log("load " + field + " = " + value);
            return value;
        }, executor);

    }

    public String merge(String name, String surname) {
        log("merge");
        return name + " " + surname;
    }

    public String process(String record) {
        log("process");
        return record.toUpperCase();
    }

    public CompletableFuture<String> save(String record) {

        return CompletableFuture.supplyAsync(() -> {
            sleep(500);
            log("save " + record);
            return "Saved: " + record;
        }, executor);

    }

    private void log(String step) {
        System.out.println(Thread.currentThread().getName() + ": " + step);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
