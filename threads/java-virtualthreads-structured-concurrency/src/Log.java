public class Log {

    private static long start = System.currentTimeMillis();

    public static void restartClock() {
        start = System.currentTimeMillis();
    }

    // Prints time since start, e.g. "[ 500 ms] orders loaded"
    // Subtasks run in virtual threads, which have no name - so no thread name here
    public static void print(String message) {
        long elapsed = System.currentTimeMillis() - start;
        System.out.printf("[%4d ms] %s%n", elapsed, message);
    }

}
