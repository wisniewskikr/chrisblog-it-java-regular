public class Worker implements Runnable {

    // Not volatile: the worker thread may never see a change made by another thread
    private boolean running = true;

    @Override
    public void run() {
        System.out.println("Worker: started");
        long iterations = 0;
        while (running) {
            iterations++; // no println() or sleep() here - they could hide the problem
        }
        System.out.println("Worker: stopped after " + iterations + " iterations");
    }

    public void stop() {
        running = false;
    }

}
