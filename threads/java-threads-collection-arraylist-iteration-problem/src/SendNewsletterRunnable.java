import java.util.ConcurrentModificationException;

public class SendNewsletterRunnable implements Runnable {

    private final SubscriberList subscribers;
    private final int count;
    private int sent;
    private int failed;

    public SendNewsletterRunnable(SubscriberList subscribers, int count) {
        this.subscribers = subscribers;
        this.count = count;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < count; i++) {
                sendOneNewsletter();
                Thread.sleep(100); // a new newsletter every 100 ms
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void sendOneNewsletter() throws InterruptedException {
        try {
            subscribers.sendNewsletter();
            sent++;
        } catch (ConcurrentModificationException e) {
            failed++;
        }
    }

    public int sent() {
        return sent;
    }

    public int failed() {
        return failed;
    }

}
