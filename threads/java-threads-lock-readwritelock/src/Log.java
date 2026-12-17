public class Log {

    private static final long START = System.currentTimeMillis();

    // Prints time since start and thread name, e.g. "[ 500 ms] writer: writing started"
    public static void print(String message) {
        long elapsed = System.currentTimeMillis() - START;
        System.out.printf("[%4d ms] %s: %s%n", elapsed, Thread.currentThread().getName(), message);
    }

}
