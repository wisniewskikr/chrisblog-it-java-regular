public class Main {

    private static final long MAIN_WORK_MILLIS = 1000;

    public static void main(String[] args) throws InterruptedException {
        callRun();
        callStartAndJoin();
        startDaemon();
    }

    // run() is a plain method call: the code runs in the main thread, no new thread is created.
    private static void callRun() {
        System.out.println("--- 1. run() ---");
        Thread worker = new Thread(new PrintStepsRunnable(), "worker-1");
        worker.run();
        System.out.println("main: run() returned - everything ran in main");
    }

    // start() creates a new thread; join() makes main wait until it ends.
    private static void callStartAndJoin() throws InterruptedException {
        System.out.println("--- 2. start() + join() ---");
        Thread worker1 = new Thread(new PrintStepsRunnable(), "worker-1");
        Thread worker2 = new Thread(new PrintStepsRunnable(), "worker-2");

        worker1.start();
        worker2.start();
        System.out.println("main: both started, main keeps going");

        worker1.join();
        worker2.join();
        System.out.println("main: both joined - workers finished");
    }

    // The JVM does not wait for daemon threads: when main ends, the heartbeat stops too.
    private static void startDaemon() throws InterruptedException {
        System.out.println("--- 3. daemon ---");
        Thread heartbeat = new Thread(new HeartbeatRunnable(), "heartbeat");
        heartbeat.setDaemon(true); // must be called before start()
        heartbeat.start();

        Thread.sleep(MAIN_WORK_MILLIS);
        System.out.println("main: ends - JVM exits, daemon is stopped");
    }

}
