public class IncrementRunnable implements Runnable {

    private Counter counter;
    private int times;

    public IncrementRunnable(Counter counter, int times) {
        this.counter = counter;
        this.times = times;
    }

    @Override
    public void run() {
        for (int i = 0; i < times; i++) {
            counter.increment();
        }
    }

}
