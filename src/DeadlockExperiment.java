
import java.util.concurrent.CountDownLatch;

public class DeadlockExperiment {

    // Перший експеримент — створення Deadlock
    private static void runDeadlock() throws InterruptedException {

        BankAccount account1 = new BankAccount(1, 1000);
        BankAccount account2 = new BankAccount(2, 1000);

        CountDownLatch bothLocked = new CountDownLatch(2);

        Thread first = new Thread(() -> {

            try {
                account1.transferWithDeadlock(account2, bothLocked);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        }, "Transfer-1-to-2");

        Thread second = new Thread(() -> {

            try {
                account2.transferWithDeadlock(account1, bothLocked);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        }, "Transfer-2-to-1");

        first.start();
        second.start();

        first.join();
        second.join();

        System.out.println("Програма завершилася.");
    }

    // Другий експеримент — виправлення Deadlock
    private static void runSafe() throws InterruptedException {

        BankAccount account1 = new BankAccount(1, 1000);
        BankAccount account2 = new BankAccount(2, 1000);

        CountDownLatch startSignal = new CountDownLatch(1);

        Thread first = new Thread(() -> {

            try {
                startSignal.await();
                account1.transferOrdered(account2);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        }, "Transfer-1-to-2");

        Thread second = new Thread(() -> {

            try {
                startSignal.await();
                account2.transferOrdered(account1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        }, "Transfer-2-to-1");

        first.start();
        second.start();

        startSignal.countDown();

        first.join();
        second.join();

        System.out.println("\nПрограма завершилася без Deadlock.");

        System.out.println(
                "Баланс рахунку 1: " + account1.getBalance() + " грн"
        );

        System.out.println(
                "Баланс рахунку 2: " + account2.getBalance() + " грн"
        );
    }

    public static void main(String[] args) throws InterruptedException {

        if (args.length > 0 && args[0].equalsIgnoreCase("safe")) {
            runSafe();
        } else {
            runDeadlock();
        }
    }
}
