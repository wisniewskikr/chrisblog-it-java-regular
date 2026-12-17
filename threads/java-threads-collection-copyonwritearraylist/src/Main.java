import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int SUBSCRIBERS = 100;
    private static final int NEWSLETTERS = 10;

    public static void main(String[] args) throws InterruptedException {

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        SubscriberList subscribers = new SubscriberList();
        SendNewsletterRunnable sender = new SendNewsletterRunnable(subscribers, NEWSLETTERS);
        executorService.submit(new SubscribeRunnable(subscribers, SUBSCRIBERS));
        executorService.submit(sender);

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        // awaitTermination() guarantees the sender's fields are visible here
        System.out.println("Newsletters sent   - expected: " + NEWSLETTERS + ", actual: " + sender.sent());
        System.out.println("Newsletters failed - expected: 0, actual: " + sender.failed() + " (ConcurrentModificationException)");

    }
}
