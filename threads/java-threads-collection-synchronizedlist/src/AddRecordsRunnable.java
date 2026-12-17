public class AddRecordsRunnable implements Runnable {

    private final RecordList records;
    private final String taskName;
    private final int count;

    public AddRecordsRunnable(RecordList records, String taskName, int count) {
        this.records = records;
        this.taskName = taskName;
        this.count = count;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < count; i++) {
                records.add(taskName + "-" + i);
            }
        } catch (RuntimeException e) {
            // submit() hides exceptions in the Future - print it, so it is visible
            System.out.println("Task " + taskName + " failed: " + e);
        }
    }

}
