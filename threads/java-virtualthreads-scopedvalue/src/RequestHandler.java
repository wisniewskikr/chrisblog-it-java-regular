public class RequestHandler {

    private final OrderService orderService = new OrderService();

    public void handle(Request request) {
        if (request.user() == null) {
            orderService.placeOrder(request.id());
            return;
        }
        // The value exists only while run() runs - no set(), no remove(), nothing can leak
        ScopedValue.where(UserContext.CURRENT_USER, request.user())
                .run(() -> orderService.placeOrder(request.id()));
    }

    // Nested scope: a new binding hides the outer one, then the outer one comes back
    public void handleAsAdminOnBehalfOf(String user, int requestId) {
        ScopedValue.where(UserContext.CURRENT_USER, "admin").run(() -> {
            orderService.placeOrder(requestId);
            ScopedValue.where(UserContext.CURRENT_USER, user)
                    .run(() -> orderService.placeOrder(requestId));
            orderService.placeOrder(requestId);
        });
    }

}
