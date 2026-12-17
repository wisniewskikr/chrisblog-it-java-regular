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

        RequestHandler handler = new RequestHandler();

        System.out.println("Part 1 - two virtual threads, each with its own value:");
        runInTwoVirtualThreads(handler);

        System.out.println("Part 2 - pool of 1 thread, no clean-up code - still no leak:");
        runInPool(handler);

        System.out.println("Part 3 - nested scope: admin acts on behalf of alice:");
        handler.handleAsAdminOnBehalfOf("alice", 5);

    }

    private static void runInTwoVirtualThreads(RequestHandler handler) throws InterruptedException {
        Thread first = Thread.ofVirtual().name("thread-A").start(() -> handler.handle(new Request(1, "alice")));
        Thread second = Thread.ofVirtual().name("thread-B").start(() -> handler.handle(new Request(2, "bob")));
        first.join();
        second.join();
    }

    // The same thread handles all requests - with ThreadLocal this leaked values
    private static void runInPool(RequestHandler handler) {
        try (ExecutorService pool = Executors.newFixedThreadPool(1)) {
            for (Request request : REQUESTS) {
                pool.submit(() -> handler.handle(request));
            }
        } // close() waits for all tasks
    }
}
