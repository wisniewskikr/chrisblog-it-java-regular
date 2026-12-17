import java.util.concurrent.Callable;

public class SlowExportCallable implements Callable<String> {

    private static final int RECORDS = 10;

    @Override
    public String call() {

        String thread = Thread.currentThread().getName();

        for (int record = 1; record <= RECORDS; record++) {
            try {
                Thread.sleep(500);  // reacts to interrupt() with InterruptedException
            } catch (InterruptedException e) {
                System.out.println(thread + ": interrupted after " + (record - 1) + " records - stopping");
                Thread.currentThread().interrupt();
                return "Stopped";
            }
            System.out.println(thread + ": record " + record + " saved");
        }

        return "Exported " + RECORDS + " records";

    }

}
