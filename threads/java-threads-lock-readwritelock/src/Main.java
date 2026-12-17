import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final int READERS = 3;

    public static void main(String[] args) throws InterruptedException {

        PriceList priceList = new PriceList();

        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= READERS; i++) {
            threads.add(new Thread(new ReaderRunnable(priceList), "reader-" + i));
        }
        threads.add(new Thread(new WriterRunnable(priceList, 120), "writer"));

        for (Thread thread : threads) {
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }

        Log.print("all threads finished");

    }
}
