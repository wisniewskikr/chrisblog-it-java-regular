import java.util.concurrent.Phaser;

public class TripPhaser extends Phaser {

    private final int stages;

    public TripPhaser(int stages) {
        this.stages = stages;
    }

    // Runs once per phase, in the last thread that arrives - like a CyclicBarrier action.
    // Returns true to terminate the phaser.
    @Override
    protected boolean onAdvance(int phase, int registeredParties) {
        Log.print("=== stage " + (phase + 1) + " finished, parties left: " + registeredParties + " ===");
        boolean lastStage = phase + 1 >= stages;
        return lastStage || registeredParties == 0;
    }

}
