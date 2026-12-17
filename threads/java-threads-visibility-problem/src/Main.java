public class Main {

    public static void main(String[] args) throws InterruptedException {

        Worker worker = new Worker();
        Thread thread = new Thread(worker, "worker");
        thread.setDaemon(true); // JVM may exit even if the worker never stops
        thread.start();

        Thread.sleep(1000); // let the loop run, so JIT can optimize it
        System.out.println("Main:   running = false");
        worker.stop();

        thread.join(3000); // wait at most 3 seconds

        if (thread.isAlive()) {
            System.out.println("Main:   worker still running - it did not see the change");
        } else {
            System.out.println("Main:   worker stopped");
        }

    }
}
