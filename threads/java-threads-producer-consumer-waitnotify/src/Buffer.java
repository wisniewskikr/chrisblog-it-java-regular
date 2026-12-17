import java.util.ArrayDeque;
import java.util.Queue;

public class Buffer {

    private final Queue<Integer> items = new ArrayDeque<>();
    private final int capacity;

    public Buffer(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void put(int item) throws InterruptedException {
        while (items.size() == capacity) { // while, not if - recheck after every wake-up
            System.out.println("producer: buffer full - waiting");
            wait(); // releases the lock and sleeps until notifyAll()
        }
        items.add(item);
        System.out.println("producer: put  " + item + " -> " + items);
        notifyAll(); // wakes up the consumer waiting on an empty buffer
    }

    public synchronized int take() throws InterruptedException {
        while (items.isEmpty()) {
            System.out.println("consumer: buffer empty - waiting");
            wait();
        }
        int item = items.remove();
        System.out.println("consumer: took " + item + " -> " + items);
        notifyAll(); // wakes up the producer waiting on a full buffer
        return item;
    }

}
