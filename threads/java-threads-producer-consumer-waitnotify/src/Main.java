public class Main {

    private static final int CAPACITY = 3;
    private static final int ITEMS = 10;

    public static void main(String[] args) throws InterruptedException {

        Buffer buffer = new Buffer(CAPACITY);

        Thread producer = new Thread(new Producer(buffer, ITEMS), "producer");
        Thread consumer = new Thread(new Consumer(buffer, ITEMS), "consumer");

        consumer.start(); // started first - finds an empty buffer and waits
        producer.start();

        producer.join();
        consumer.join();

        System.out.println("main: all " + ITEMS + " items produced and consumed");

    }
}
