public class HeartbeatRunnable implements Runnable {

    // Runs always in the scheduler thread, one run at a time - no need for AtomicInteger
    private int beats = 0;

    @Override
    public void run() {
        beats++;
        Log.print("heartbeat #" + beats + " - service is alive");
    }

}
