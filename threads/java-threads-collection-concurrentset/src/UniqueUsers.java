import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class UniqueUsers {

    // There is no ConcurrentHashSet class - this is a Set view of a ConcurrentHashMap
    private final Set<String> users = ConcurrentHashMap.newKeySet();

    // Thread-safe: add() is one atomic step on a ConcurrentHashMap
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
