public class OrderService {

    // Deep in the call chain - reads the user from the context, not from a parameter
    public void placeOrder(int requestId) {
        System.out.printf("  [%s] request %d: order placed by %s%n",
                Thread.currentThread().getName(), requestId, UserContext.get());
    }

}
