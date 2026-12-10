
public class MissedPaymentsCounter {

    private int missedPayments = 0;

    // Звичайне збільшення без синхронізації
    public void increment() {
        missedPayments++;
    }

    // Збільшення із синхронізацією
    public synchronized void incrementSynchronized() {
        missedPayments++;
    }

    // Отримання поточного значення
    public int getMissedPayments() {
        return missedPayments;
    }
}
