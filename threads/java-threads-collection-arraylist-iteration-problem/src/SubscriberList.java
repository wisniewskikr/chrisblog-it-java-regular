import java.util.ArrayList;
import java.util.List;

public class SubscriberList {

    private final List<String> subscribers = new ArrayList<>(); // not thread-safe

    public void subscribe(String email) {
        subscribers.add(email);
    }

    // Iterates over the list - the iterator throws ConcurrentModificationException
    // when another thread adds a subscriber in the meantime
    public void sendNewsletter() throws InterruptedException {
        for (String subscriber : subscribers) {
            sendEmail(subscriber);
        }
    }

    private void sendEmail(String subscriber) throws InterruptedException {
        Thread.sleep(1); // simulated sending
    }

}
