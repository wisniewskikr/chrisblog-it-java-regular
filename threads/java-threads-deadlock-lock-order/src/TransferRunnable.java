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

        // Fixed lock order: always the account with the smaller name first
        Account firstLock = from.getName().compareTo(to.getName()) < 0 ? from : to;
        Account secondLock = firstLock == from ? to : from;

        synchronized (firstLock) {
            System.out.println(thread + ": locked " + firstLock.getName() + ", waiting for " + secondLock.getName());
            pause();
            synchronized (secondLock) {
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
