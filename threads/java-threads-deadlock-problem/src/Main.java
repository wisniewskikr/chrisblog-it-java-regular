import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;

public class Main {
    public static void main(String[] args) throws InterruptedException {

        Account a = new Account("A", 100);
        Account b = new Account("B", 100);

        // Locks taken in opposite order: A -> B and B -> A
        Thread first = new Thread(new TransferRunnable(a, b, 10), "transfer-A-to-B");
        Thread second = new Thread(new TransferRunnable(b, a, 20), "transfer-B-to-A");

        // Daemon threads - the JVM can exit even though they hang forever
        first.setDaemon(true);
        second.setDaemon(true);

        first.start();
        second.start();

        first.join(2000);
        second.join(2000);

        if (!first.isAlive() && !second.isAlive()) {
            System.out.println("main: both transfers finished");
            return;
        }

        System.out.println("main: transfers did not finish in 2 s - deadlock");
        printDeadlockedThreads();

    }

    private static void printDeadlockedThreads() {
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();
        long[] ids = threadMXBean.findDeadlockedThreads();
        if (ids == null) {
            return;
        }
        for (ThreadInfo info : threadMXBean.getThreadInfo(ids)) {
            System.out.println("main: " + info.getThreadName() + " waits for a lock held by " + info.getLockOwnerName());
        }
    }
}
