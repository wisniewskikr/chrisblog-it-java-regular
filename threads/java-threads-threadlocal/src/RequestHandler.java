public class RequestHandler {

    private final OrderService orderService = new OrderService();
    private final boolean cleanUp;

    public RequestHandler(boolean cleanUp) {
        this.cleanUp = cleanUp;
    }

    public void handle(Request request) {
        if (request.user() != null) {
            UserContext.set(request.user()); // like a login filter
        }
        try {
            orderService.placeOrder(request.id());
        } finally {
            if (cleanUp) {
                UserContext.clear(); // the thread goes back to the pool clean
            }
        }
    }

}
