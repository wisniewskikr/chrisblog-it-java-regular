public class Producer implements Runnable {

    private final Buffer buffer;
    private final int items;

    public Producer(Buffer buffer, int items) {
        this.buffer = buffer;
        this.items = items;
    }

    @Override
    public void run() {
        try {
            for (int item = 1; item <= items; item++) {
                buffer.put(item);
                Thread.sleep(100); // fast producer
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
