
public class CounterExperiment {

    private static final int THREADS = 12;
    private static final int INCREMENTS = 40_000;
    private static final int EXPECTED = THREADS * INCREMENTS;

    // Метод запуску експерименту
    private static int runExperiment(boolean synchronizedVersion)
            throws InterruptedException {

        MissedPaymentsCounter counter = new MissedPaymentsCounter();

        Thread[] threads = new Thread[THREADS];

        // Створення потоків
        for (int i = 0; i < THREADS; i++) {

            threads[i] = new Thread(() -> {

                for (int j = 0; j < INCREMENTS; j++) {

                    if (synchronizedVersion) {
                        counter.incrementSynchronized();
                    } else {
                        counter.increment();
                    }

                }

            }, "Counter-" + (i + 1));
        }

        // Запуск потоків
        for (Thread thread : threads) {
            thread.start();
        }

        // Очікування завершення всіх потоків
        for (Thread thread : threads) {
            thread.join();
        }

        return counter.getMissedPayments();
    }

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Практична робота №9");
        System.out.println("Варіант №4");
        System.out.println("Кількість потоків: " + THREADS);
        System.out.println("Збільшень на потік: " + INCREMENTS);
        System.out.println("Очікуваний результат: " + EXPECTED);

        System.out.println("\nБез synchronized:");

        for (int i = 1; i <= 3; i++) {
            int result = runExperiment(false);

            System.out.println(
                    "Запуск " + i + ": " + result + " / " + EXPECTED
            );
        }

        System.out.println("\nІз synchronized:");

        for (int i = 1; i <= 3; i++) {
            int result = runExperiment(true);

            System.out.println(
                    "Запуск " + i + ": " + result + " / " + EXPECTED
            );
        }
    }
}
