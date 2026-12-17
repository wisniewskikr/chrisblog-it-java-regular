import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecordList {

    private final List<String> records = Collections.synchronizedList(new ArrayList<>());

    // Thread-safe: every call on a synchronized list takes the list's lock
    public void add(String record) {
        records.add(record);
    }

    public int size() {
        return records.size();
    }

    // Iteration is many calls - it must be wrapped in synchronized on the list itself
    public int countNulls() {
        int nulls = 0;
        synchronized (records) {
            for (String record : records) {
                if (record == null) {
                    nulls++;
                }
            }
        }
        return nulls;
    }

}
