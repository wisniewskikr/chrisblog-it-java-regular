public class Worker implements Runnable {

    // volatile: every read sees the latest write made by any thread
    private volatile boolean running = true;

    @Override
    public void run() {
        System.out.println("Worker: started");
        long iterations = 0;
        while (running) {
            iterations++;
        }
        System.out.println("Worker: stopped after " + iterations + " iterations");
    }

    public void stop() {
        running = false;
    }

}
