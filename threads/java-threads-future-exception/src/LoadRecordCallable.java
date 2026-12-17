import java.util.concurrent.Callable;

public class LoadRecordCallable implements Callable<String> {

    private final String record;

    public LoadRecordCallable(String record) {
        this.record = record;
    }

    @Override
    public String call() throws Exception {
        System.out.println(Thread.currentThread().getName() + ": load '" + record + "'");
        if (record.isBlank()) {
            throw new IllegalArgumentException("record is empty");
        }
        return "Loaded: " + record;
    }

}
