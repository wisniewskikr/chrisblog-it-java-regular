import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Counter {

    private static final long TIMEOUT_SECONDS = 1;

    private final Lock lock = new ReentrantLock();
    private int count = 0;

    // Thread-safe: waits for the lock at most 1 second; returns false if the lock was not taken
    public boolean increment() throws InterruptedException {
        if (!lock.tryLock(TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
            return false;
        }
        try {
            count++;
            return true;
        } finally {
            lock.unlock(); // always in finally
        }
    }

    public int getCount() {
        lock.lock();
        try {
            return count;
        } finally {
            lock.unlock();
        }
    }

}
