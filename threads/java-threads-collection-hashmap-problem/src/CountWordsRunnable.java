import java.util.List;

public class CountWordsRunnable implements Runnable {

    private final WordCounter counter;
    private final List<String> words;

    public CountWordsRunnable(WordCounter counter, List<String> words) {
        this.counter = counter;
        this.words = words;
    }

    @Override
    public void run() {
        for (String word : words) {
            counter.add(word);
        }
    }

}
