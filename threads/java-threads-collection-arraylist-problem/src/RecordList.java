import java.util.ArrayList;
import java.util.List;

public class RecordList {

    private final List<String> records = new ArrayList<>(); // not thread-safe

    // Not thread-safe: add() writes elementData[size] and then size++ - 2 steps,
    // and 2 threads can grow the inner array at the same time
    public void add(String record) {
        records.add(record);
    }

    public int size() {
        return records.size();
    }

    public int countNulls() {
        int nulls = 0;
        for (String record : records) {
            if (record == null) {
                nulls++;
            }
        }
        return nulls;
    }

}
