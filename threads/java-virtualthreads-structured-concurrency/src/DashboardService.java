import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;

public class DashboardService {

    private final UserService userService = new UserService();
    private final OrderService orderService = new OrderService();

    // Both calls run in parallel, each in its own virtual thread.
    // They succeed together or fail together - one failure cancels the other.
    public Dashboard load(boolean ordersFail) throws InterruptedException, ExecutionException {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            Subtask<String> user = scope.fork(userService::findUser);
            Subtask<List<String>> orders = scope.fork(() -> orderService.findOrders(ordersFail));

            scope.join()           // wait for both, or for the first failure
                 .throwIfFailed(); // rethrow the failure as ExecutionException

            return new Dashboard(user.get(), orders.get());
        } // close() - no subtask outlives the scope
    }

}
