import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final long HEARTBEAT_START_MS = 500;
    private static final long HEARTBEAT_PERIOD_MS = 1000;
    private static final long REMINDER_DELAY_MS = 2000;
    private static final long RUN_TIME_MS = 5000;

    public static void main(String[] args) throws InterruptedException {

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        Log.print("scheduler started");

        // Repeated task: first run after 500 ms, then every 1000 ms
        ScheduledFuture<?> heartbeat = scheduler.scheduleAtFixedRate(
                new HeartbeatRunnable(), HEARTBEAT_START_MS, HEARTBEAT_PERIOD_MS, TimeUnit.MILLISECONDS);

        // One-time task: runs once after 2000 ms
        scheduler.schedule(() -> Log.print("reminder - runs only once"), REMINDER_DELAY_MS, TimeUnit.MILLISECONDS);

        Thread.sleep(RUN_TIME_MS);

        heartbeat.cancel(false); // no more runs; false = do not interrupt a running one
        scheduler.shutdown();
        scheduler.awaitTermination(1, TimeUnit.SECONDS);
        Log.print("scheduler stopped");

    }
}
