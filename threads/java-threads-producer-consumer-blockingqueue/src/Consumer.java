import java.util.concurrent.BlockingQueue;

public class Consumer implements Runnable {

    private final BlockingQueue<Integer> queue;
    private final int items;

    public Consumer(BlockingQueue<Integer> queue, int items) {
        this.queue = queue;
        this.items = items;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < items; i++) {
                int item = queue.take(); // waits while the queue is empty
                System.out.println("consumer: took " + item + " (" + queue.size() + " left)");
                Thread.sleep(300); // slow consumer
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
