public class LoggingExceptionHandler implements Thread.UncaughtExceptionHandler {

    // Called by the JVM when an exception leaves run() of the thread.
    @Override
    public void uncaughtException(Thread thread, Throwable error) {
        System.out.println("handler: " + thread.getName() + " failed: " + error);
    }

}
