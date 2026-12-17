public class ExportTask implements Runnable {

    private static final long WORK_MILLIS = 1000;

    private final int number;

    public ExportTask(int number) {
        this.number = number;
    }

    @Override
    public void run() {
        System.out.println(Thread.currentThread().getName() + ": export task " + number);
        try {
            Thread.sleep(WORK_MILLIS); // simulates a slow export
        } catch (InterruptedException e) {
            // Restore the interrupt flag so the caller knows the thread was interrupted.
            Thread.currentThread().interrupt();
        }
    }

}
