import java.util.HashSet;
import java.util.Set;

public class UniqueUsers {

    private final Set<String> users = new HashSet<>(); // not thread-safe

    // Not thread-safe: HashSet is a HashMap inside - 2 threads adding or resizing
    // at the same time can lose or duplicate entries, and size++ is not atomic
    public void add(String user) {
        users.add(user);
    }

    public int size() {
        return users.size();
    }

    public boolean contains(String user) {
        return users.contains(user);
    }

}
