public class Main {
    public static void main(String[] args) throws InterruptedException {

        Account a = new Account("A", 100);
        Account b = new Account("B", 100);

        // Same transfers as in deadlock-problem: A -> B and B -> A
        Thread first = new Thread(new TransferRunnable(a, b, 10), "transfer-A-to-B");
        Thread second = new Thread(new TransferRunnable(b, a, 20), "transfer-B-to-A");

        first.start();
        second.start();

        first.join();
        second.join();

        System.out.println("main: both transfers finished");
        System.out.println("main: A = " + a.getBalance() + ", B = " + b.getBalance());

    }
}
