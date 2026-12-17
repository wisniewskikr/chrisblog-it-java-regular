import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SubscriberList {

    private final List<String> subscribers = new CopyOnWriteArrayList<>();

    // Every add() copies the whole inner array - cheap to read, expensive to write
    public void subscribe(String email) {
        subscribers.add(email);
    }

    // The iterator works on a snapshot of the array - adds made meanwhile are not seen
    // and never cause ConcurrentModificationException
    public void sendNewsletter() throws InterruptedException {
        for (String subscriber : subscribers) {
            sendEmail(subscriber);
        }
    }

    private void sendEmail(String subscriber) throws InterruptedException {
        Thread.sleep(1); // simulated sending
    }

}
