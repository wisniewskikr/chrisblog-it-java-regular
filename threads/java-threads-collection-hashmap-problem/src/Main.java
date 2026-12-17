import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int DISTINCT_WORDS = 1_000;
    private static final int REPEATS = 10;

    public static void main(String[] args) throws InterruptedException {

        List<String> words = createWords();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        WordCounter counter = new WordCounter();
        executorService.submit(new CountWordsRunnable(counter, words));
        executorService.submit(new CountWordsRunnable(counter, words));

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Distinct words - expected: " + DISTINCT_WORDS + ", actual: " + counter.distinctWords());
        System.out.println("Total count    - expected: " + (2 * words.size()) + ", actual: " + counter.totalCount());

    }

    // word-0 ... word-999, repeated 10 times = 10 000 words
    private static List<String> createWords() {
        List<String> words = new ArrayList<>();
        for (int repeat = 0; repeat < REPEATS; repeat++) {
            for (int i = 0; i < DISTINCT_WORDS; i++) {
                words.add("word-" + i);
            }
        }
        return words;
    }
}
