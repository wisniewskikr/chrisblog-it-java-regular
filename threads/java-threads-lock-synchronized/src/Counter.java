public class Counter {

    private int count = 0;

    // Thread-safe: only one thread at a time can run a synchronized method of the same object
    public synchronized void increment() {
        count++;
    }

    public synchronized int getCount() {
        return count;
    }

}
