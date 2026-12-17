public class SleepTask implements Runnable {

    private static final long SLEEP_MILLIS = 1000;

    // Simulates waiting for I/O (database, HTTP). No CPU work at all.
    @Override
    public void run() {
        try {
            Thread.sleep(SLEEP_MILLIS);
        } catch (InterruptedException e) {
            // Restore the interrupt flag so the caller knows the thread was interrupted.
            Thread.currentThread().interrupt();
        }
    }

}
