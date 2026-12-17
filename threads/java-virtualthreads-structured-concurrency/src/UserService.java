public class UserService {

    // Slow call - e.g. a user database
    public String findUser() throws InterruptedException {
        Log.print("user: loading...");
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Log.print("user: cancelled - no longer needed");
            throw e;
        }
        Log.print("user: loaded");
        return "alice";
    }

}
