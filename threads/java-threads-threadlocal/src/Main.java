import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    private static final List<Request> REQUESTS = List.of(
            new Request(1, "alice"),
            new Request(2, null),
            new Request(3, "bob"),
            new Request(4, null));

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Part 1 - two threads, each with its own value:");
        runInTwoThreads();

        System.out.println("Part 2 - pool of 1 thread, no remove() - value leaks to the next request:");
        runInPool(new RequestHandler(false));

        System.out.println("Part 3 - pool of 1 thread, remove() in finally - no leak:");
        runInPool(new RequestHandler(true));

    }

    // Both threads use the same ThreadLocal at the same time - neither sees the other's value
    private static void runInTwoThreads() throws InterruptedException {
        RequestHandler handler = new RequestHandler(true);
        Thread first = new Thread(() -> handler.handle(new Request(1, "alice")), "thread-A");
        Thread second = new Thread(() -> handler.handle(new Request(2, "bob")), "thread-B");
        first.start();
        second.start();
        first.join();
        second.join();
    }

    // One thread handles all requests one after another - like a busy server pool
    private static void runInPool(RequestHandler handler) {
        try (ExecutorService pool = Executors.newFixedThreadPool(1)) {
            for (Request request : REQUESTS) {
                pool.submit(() -> handler.handle(request));
            }
        } // close() waits for all tasks
    }
}
