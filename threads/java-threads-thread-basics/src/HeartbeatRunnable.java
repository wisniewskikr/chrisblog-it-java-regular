public class HeartbeatRunnable implements Runnable {

    private static final long BEAT_MILLIS = 300;

    // Never ends on its own. As a daemon thread it stops when the JVM exits.
    @Override
    public void run() {
        while (true) {
            System.out.println(Thread.currentThread().getName() + ": beat");
            try {
                Thread.sleep(BEAT_MILLIS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

}
