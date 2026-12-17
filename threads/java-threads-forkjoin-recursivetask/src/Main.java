import java.util.concurrent.ForkJoinPool;

public class Main {

    private static final int SIZE = 50_000_000;

    public static void main(String[] args) {

        long[] numbers = createNumbers();
        long expected = (long) SIZE * (SIZE + 1) / 2; // 1 + 2 + ... + SIZE

        long start = System.currentTimeMillis();
        long sequentialSum = sumSequentially(numbers);
        System.out.printf("Sequential sum: %d (%d ms)%n", sequentialSum, System.currentTimeMillis() - start);

        // ForkJoinPool is AutoCloseable since Java 19; default parallelism = number of CPU cores
        try (ForkJoinPool pool = new ForkJoinPool()) {
            start = System.currentTimeMillis();
            long parallelSum = pool.invoke(new SumTask(numbers, 0, numbers.length));
            System.out.printf("Parallel sum:   %d (%d ms)%n", parallelSum, System.currentTimeMillis() - start);
            System.out.printf("Parallelism: %d, leaf tasks: %d, worker threads used: %d%n",
                    pool.getParallelism(), SumTask.leafTasks(), SumTask.workerThreads());
        }

        System.out.println("Expected sum:   " + expected);

    }

    private static long[] createNumbers() {
        long[] numbers = new long[SIZE];
        for (int i = 0; i < SIZE; i++) {
            numbers[i] = i + 1;
        }
        return numbers;
    }

    private static long sumSequentially(long[] numbers) {
        long sum = 0;
        for (long number : numbers) {
            sum += number;
        }
        return sum;
    }
}
