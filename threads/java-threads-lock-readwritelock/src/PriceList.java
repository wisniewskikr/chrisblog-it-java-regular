import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class PriceList {

    // true = fair mode: a waiting writer is not overtaken by new readers
    private final ReadWriteLock lock = new ReentrantReadWriteLock(true);
    private int price = 100;

    // Many readers at once
    public int read() throws InterruptedException {
        lock.readLock().lock();
        try {
            Log.print("reading started");
            Thread.sleep(500); // slow read
            Log.print("read price " + price);
            return price;
        } finally {
            lock.readLock().unlock();
        }
    }

    // One writer alone - no readers, no other writers
    public void update(int newPrice) throws InterruptedException {
        lock.writeLock().lock();
        try {
            Log.print("writing started");
            Thread.sleep(500); // slow write
            price = newPrice;
            Log.print("price set to " + newPrice);
        } finally {
            lock.writeLock().unlock();
        }
    }

}
