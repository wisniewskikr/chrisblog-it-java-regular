public class IncrementRunnable implements Runnable {

    private Counter counter;
    private int times;

    public IncrementRunnable(Counter counter, int times) {
        this.counter = counter;
        this.times = times;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < times; i++) {
                if (!counter.increment()) {
                    System.out.println(Thread.currentThread().getName() + ": lock timeout - increment skipped");
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
