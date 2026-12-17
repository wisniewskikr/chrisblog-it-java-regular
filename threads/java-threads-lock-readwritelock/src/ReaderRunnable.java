public class ReaderRunnable implements Runnable {

    private final PriceList priceList;

    public ReaderRunnable(PriceList priceList) {
        this.priceList = priceList;
    }

    @Override
    public void run() {
        try {
            priceList.read();
            priceList.read(); // second read - waits until the writer finishes
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
