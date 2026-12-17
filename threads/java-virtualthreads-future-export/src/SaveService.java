import java.util.concurrent.ThreadLocalRandom;

public class SaveService {

    private static final int MIN_SECONDS = 1;
    private static final int MAX_SECONDS = 5;

    // Simulates a slow save, e.g. writing a record to a database.
    public void save() {
        int seconds = ThreadLocalRandom.current().nextInt(MIN_SECONDS, MAX_SECONDS + 1);
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            // Restore the interrupt flag so the caller knows the thread was interrupted.
            Thread.currentThread().interrupt();
        }
    }

}
