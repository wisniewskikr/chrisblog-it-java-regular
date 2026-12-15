import java.util.concurrent.ThreadLocalRandom;

public class LoadService {

    private static final int MIN_SECONDS = 1;
    private static final int MAX_SECONDS = 5;

    // Simulates a slow load, e.g. reading a record from an external system.
    // InterruptedException is passed on: a Callable may throw checked exceptions.
    public String load(int recordId) throws InterruptedException {
        int seconds = ThreadLocalRandom.current().nextInt(MIN_SECONDS, MAX_SECONDS + 1);
        Thread.sleep(seconds * 1000L);
        return "Record-" + recordId;
    }

}
