public class SaveRecordRunnable implements Runnable {

    private final String record;

    public SaveRecordRunnable(String record) {
        this.record = record;
    }

    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName() + ": save '" + record + "'");
        if (record.isBlank()) {
            throw new IllegalArgumentException("record is empty");
        }
    }

}
