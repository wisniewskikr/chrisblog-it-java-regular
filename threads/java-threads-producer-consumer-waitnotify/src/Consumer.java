public class Consumer implements Runnable {

    private final Buffer buffer;
    private final int items;

    public Consumer(Buffer buffer, int items) {
        this.buffer = buffer;
        this.items = items;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < items; i++) {
                buffer.take();
                Thread.sleep(300); // slow consumer
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
