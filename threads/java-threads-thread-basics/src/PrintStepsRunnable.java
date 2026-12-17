public class PrintStepsRunnable implements Runnable {

    private static final int STEPS = 3;
    private static final long STEP_MILLIS = 200;

    @Override
    public void run() {
        for (int step = 1; step <= STEPS; step++) {
            System.out.println(Thread.currentThread().getName() + ": step " + step);
            sleep(STEP_MILLIS);
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            // Restore the interrupt flag so the caller knows the thread was interrupted.
            Thread.currentThread().interrupt();
        }
    }

}
