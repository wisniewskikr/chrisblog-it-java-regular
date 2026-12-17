public class SubscribeRunnable implements Runnable {

    private final SubscriberList subscribers;
    private final int count;

    public SubscribeRunnable(SubscriberList subscribers, int count) {
        this.subscribers = subscribers;
        this.count = count;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < count; i++) {
                subscribers.subscribe("user-" + i + "@example.com");
                Thread.sleep(10); // a new subscriber every 10 ms
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
