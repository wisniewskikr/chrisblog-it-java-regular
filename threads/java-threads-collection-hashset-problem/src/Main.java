import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int DISTINCT_USERS = 1_000;
    private static final int REPEATS = 10;

    public static void main(String[] args) throws InterruptedException {

        List<String> users = createUsers();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        UniqueUsers uniqueUsers = new UniqueUsers();
        executorService.submit(new AddUsersRunnable(uniqueUsers, users));
        executorService.submit(new AddUsersRunnable(uniqueUsers, users));

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Unique users  - expected: " + DISTINCT_USERS + ", actual: " + uniqueUsers.size());
        System.out.println("Missing users - expected: 0, actual: " + countMissing(uniqueUsers));

    }

    // user-0 ... user-999, repeated 10 times = 10 000 visits
    private static List<String> createUsers() {
        List<String> users = new ArrayList<>();
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            for (int i = 0; i < DISTINCT_USERS; i++) {
                users.add("user-" + i);
            }
        }
        return users;
    }

    private static int countMissing(UniqueUsers uniqueUsers) {
        int missing = 0;
        for (int i = 0; i < DISTINCT_USERS; i++) {
            if (!uniqueUsers.contains("user-" + i)) {
                missing++;
            }
        }
        return missing;
    }
}
