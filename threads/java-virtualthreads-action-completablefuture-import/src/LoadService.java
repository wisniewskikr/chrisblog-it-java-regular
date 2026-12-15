import java.util.concurrent.ThreadLocalRandom;

public class LoadService {

    private static final int MIN_SECONDS = 1;
    private static final int MAX_SECONDS = 5;

    // Simulates a slow load, e.g. reading a record from an external system.
    // supplyAsync() takes a Supplier, which cannot throw checked exceptions,
    // so InterruptedException is turned into an unchecked one.
    public String load(int recordId) {
        int seconds = ThreadLocalRandom.current().nextInt(MIN_SECONDS, MAX_SECONDS + 1);
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            // Restore the interrupt flag so the caller knows the thread was interrupted.
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Loading Record-" + recordId + " was interrupted", e);
        }
        return "Record-" + recordId;
    }

}
