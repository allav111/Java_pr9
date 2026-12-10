
import java.util.concurrent.CountDownLatch;

public class BankAccount {

    private final int id;
    private int balance;

    private static final int TRANSFER_AMOUNT = 100;

    public BankAccount(int id, int balance) {
        this.id = id;
        this.balance = balance;
    }

    // Небезпечний метод переказу — може виникнути Deadlock
    public void transferWithDeadlock(
            BankAccount receiver,
            CountDownLatch bothSourcesLocked
    ) throws InterruptedException {

        synchronized (this) {

            System.out.println(
                    Thread.currentThread().getName()
                            + " захопив рахунок " + id
            );

            Thread.sleep(50);

            bothSourcesLocked.countDown();
            bothSourcesLocked.await();

            System.out.println(
                    Thread.currentThread().getName()
                            + " очікує рахунок " + receiver.id
            );

            synchronized (receiver) {
                makeTransfer(receiver);
            }
        }
    }

    // Безпечний метод переказу
    // Монітори захоплюються за зростанням id
    public void transferOrdered(BankAccount receiver)
            throws InterruptedException {

        BankAccount first;
        BankAccount second;

        if (this.id < receiver.id) {
            first = this;
            second = receiver;
        } else {
            first = receiver;
            second = this;
        }

        synchronized (first) {

            Thread.sleep(50);

            synchronized (second) {
                makeTransfer(receiver);
            }
        }
    }

    // Виконання переказу
    private void makeTransfer(BankAccount receiver) {

        if (balance >= TRANSFER_AMOUNT) {

            balance -= TRANSFER_AMOUNT;
            receiver.balance += TRANSFER_AMOUNT;

            System.out.println(
                    Thread.currentThread().getName()
                            + ": переказано " + TRANSFER_AMOUNT
                            + " грн з рахунку " + id
                            + " на рахунок " + receiver.id
            );

        } else {
            System.out.println("Недостатньо коштів!");
        }
    }

    public int getBalance() {
        return balance;
    }
}
