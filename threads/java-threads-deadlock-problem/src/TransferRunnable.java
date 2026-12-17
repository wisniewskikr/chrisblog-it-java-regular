public class TransferRunnable implements Runnable {

    private final Account from;
    private final Account to;
    private final int amount;

    public TransferRunnable(Account from, Account to, int amount) {
        this.from = from;
        this.to = to;
        this.amount = amount;
    }

    @Override
    public void run() {

        String thread = Thread.currentThread().getName();

        synchronized (from) {
            System.out.println(thread + ": locked " + from.getName() + ", waiting for " + to.getName());
            pause(); // gives the other thread time to lock its first account
            synchronized (to) {
                from.withdraw(amount);
                to.deposit(amount);
                System.out.println(thread + ": transferred " + amount);
            }
        }

    }

    private void pause() {
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
