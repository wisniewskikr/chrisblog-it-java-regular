import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class WordCounter {

    private final Map<String, Integer> counts = new ConcurrentHashMap<>();

    // Thread-safe: merge() reads, adds 1 and writes in one atomic step
    public void add(String word) {
        counts.merge(word, 1, Integer::sum);
    }

    public int distinctWords() {
        return counts.size();
    }

    public int totalCount() {
        int total = 0;
        for (int count : counts.values()) {
            total += count;
        }
        return total;
    }

}
