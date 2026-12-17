import java.util.concurrent.ExecutionException;

public class Main {

    public static void main(String[] args) throws InterruptedException {

        DashboardService dashboardService = new DashboardService();

        System.out.println("Run 1 - both subtasks succeed:");
        loadDashboard(dashboardService, false);

        System.out.println();
        System.out.println("Run 2 - orders fail, user is cancelled:");
        loadDashboard(dashboardService, true);

    }

    private static void loadDashboard(DashboardService dashboardService, boolean ordersFail) throws InterruptedException {
        Log.restartClock();
        try {
            Dashboard dashboard = dashboardService.load(ordersFail);
            Log.print("dashboard ready: " + dashboard);
        } catch (ExecutionException e) {
            Log.print("dashboard failed: " + e.getCause().getMessage());
        }
    }
}
