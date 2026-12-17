import java.util.concurrent.Phaser;

public class HikerRunnable implements Runnable {

    private final Phaser phaser;
    private final long walkMillis;
    private final int leaveAfterStage; // 0 = goes to the end

    public HikerRunnable(Phaser phaser, long walkMillis, int leaveAfterStage) {
        this.phaser = phaser;
        this.walkMillis = walkMillis;
        this.leaveAfterStage = leaveAfterStage;
    }

    @Override
    public void run() {
        try {
            while (!phaser.isTerminated()) {
                int stage = phaser.getPhase() + 1;
                walk(stage);
                if (stage == leaveAfterStage) {
                    Log.print("leaves the group");
                    phaser.arriveAndDeregister(); // arrives one last time and stops counting
                    return;
                }
                phaser.arriveAndAwaitAdvance();   // waits for the others
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void walk(int stage) throws InterruptedException {
        Log.print("walks stage " + stage);
        Thread.sleep(walkMillis);
        Log.print("reached the end of stage " + stage);
    }

}
