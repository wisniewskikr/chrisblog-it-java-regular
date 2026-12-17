import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

public class RecordPipeline {

    private final ExecutorService executor;

    public RecordPipeline(ExecutorService executor) {
        this.executor = executor;
    }

    public CompletableFuture<String> run(String record) {

        return CompletableFuture
                .supplyAsync(() -> load(record), executor)
                .thenApply(this::process)
                .thenApply(this::save);

    }

    private String load(String record) {
        log("load '" + record + "'");
        return record;
    }

    private String process(String record) {
        log("process '" + record + "'");
        if (record.isBlank()) {
            throw new IllegalArgumentException("record is empty");
        }
        return record.toUpperCase();
    }

    private String save(String record) {
        log("save '" + record + "'");
        return "Saved: " + record;
    }

    private void log(String step) {
        System.out.println("  " + Thread.currentThread().getName() + ": " + step);
    }

}
