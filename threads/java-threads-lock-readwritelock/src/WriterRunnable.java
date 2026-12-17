public class WriterRunnable implements Runnable {

    private final PriceList priceList;
    private final int newPrice;

    public WriterRunnable(PriceList priceList, int newPrice) {
        this.priceList = priceList;
        this.newPrice = newPrice;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(100); // starts when the readers already hold the lock
            Log.print("wants to write");
            priceList.update(newPrice);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
