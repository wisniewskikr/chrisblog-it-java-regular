import java.util.HashMap;
import java.util.Map;

public class WordCounter {

    private final Map<String, Integer> counts = new HashMap<>(); // not thread-safe

    // Not thread-safe: get and put are 2 separate steps, and HashMap itself breaks when 2 threads resize it
    public void add(String word) {
        counts.put(word, counts.getOrDefault(word, 0) + 1);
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
