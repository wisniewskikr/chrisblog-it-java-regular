import java.util.concurrent.BlockingQueue;

public class Producer implements Runnable {

    private final BlockingQueue<Integer> queue;
    private final int items;

    public Producer(BlockingQueue<Integer> queue, int items) {
        this.queue = queue;
        this.items = items;
    }

    @Override
    public void run() {
        try {
            for (int item = 1; item <= items; item++) {
                queue.put(item); // waits while the queue is full
                System.out.println("producer: put  " + item);
                Thread.sleep(100); // fast producer
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
