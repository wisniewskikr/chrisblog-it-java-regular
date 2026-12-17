import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Main {

    private static final int CAPACITY = 3;
    private static final int ITEMS = 10;

    public static void main(String[] args) throws InterruptedException {

        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(CAPACITY);

        Thread producer = new Thread(new Producer(queue, ITEMS), "producer");
        Thread consumer = new Thread(new Consumer(queue, ITEMS), "consumer");

        consumer.start(); // started first - take() waits for the first item
        producer.start();

        producer.join();
        consumer.join();

        System.out.println("main: all " + ITEMS + " items produced and consumed");

    }
}
