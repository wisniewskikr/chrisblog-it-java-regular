public class Counter {

    private int count = 0;

    // Not thread-safe: count++ is read, add, write - 3 steps that threads can interleave
    public void increment() {
        count++;
    }

    public int getCount() {
        return count;
    }

}
