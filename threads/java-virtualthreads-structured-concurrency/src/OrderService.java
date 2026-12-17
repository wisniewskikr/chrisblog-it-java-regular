import java.util.List;

public class OrderService {

    // Faster call - e.g. an order service; may fail
    public List<String> findOrders(boolean fail) throws InterruptedException {
        Log.print("orders: loading...");
        Thread.sleep(500);
        if (fail) {
            Log.print("orders: failed");
            throw new IllegalStateException("order service unavailable");
        }
        Log.print("orders: loaded");
        return List.of("book", "pen");
    }

}
