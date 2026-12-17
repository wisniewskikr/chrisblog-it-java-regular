import java.util.List;

public class AddUsersRunnable implements Runnable {

    private final UniqueUsers uniqueUsers;
    private final List<String> users;

    public AddUsersRunnable(UniqueUsers uniqueUsers, List<String> users) {
        this.uniqueUsers = uniqueUsers;
        this.users = users;
    }

    @Override
    public void run() {
        for (String user : users) {
            uniqueUsers.add(user);
        }
    }

}
