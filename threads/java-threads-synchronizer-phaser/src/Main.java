import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Phaser;

public class Main {

    private static final int STAGES = 3;

    public static void main(String[] args) throws InterruptedException {

        Phaser phaser = new TripPhaser(STAGES);
        List<Thread> hikers = new ArrayList<>();

        // The main thread is the guide - a party too, so it can hold stage 2 open for a new hiker
        phaser.register();

        hikers.add(startHiker(phaser, "hiker-1", 300, 0));
        hikers.add(startHiker(phaser, "hiker-2", 500, 0));
        hikers.add(startHiker(phaser, "hiker-3", 400, 1)); // leaves after stage 1

        phaser.arriveAndAwaitAdvance(); // guide waits until stage 1 is finished

        // Stage 2 cannot finish yet - the guide has not arrived. Safe to add a new party.
        Log.print("hiker-4 joins the group");
        hikers.add(startHiker(phaser, "hiker-4", 200, 0));

        phaser.arriveAndDeregister(); // guide stops counting - the hikers go on alone

        for (Thread hiker : hikers) {
            hiker.join();
        }
        Log.print("trip finished, phaser terminated: " + phaser.isTerminated());

    }

    private static Thread startHiker(Phaser phaser, String name, long walkMillis, int leaveAfterStage) {
        phaser.register(); // register BEFORE start, so the phase cannot advance without this hiker
        Thread hiker = new Thread(new HikerRunnable(phaser, walkMillis, leaveAfterStage), name);
        hiker.start();
        return hiker;
    }
}
