import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class PoolExample {

    public static void main(String[] args) throws InterruptedException {

        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                3, 3, 1, TimeUnit.SECONDS, new LinkedBlockingQueue<>(3));


        executor.setRejectedExecutionHandler((task, pool) -> {
            try {
                pool.getQueue().put(task);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RejectedExecutionException(
                        "Прервано в процессе ожидания свободного места в очереди", e);
            }
        });

        // Сколько задач выполнилось
        AtomicInteger count = new AtomicInteger(0);

        // Сколько задач выполняется прямо сейчас
        AtomicInteger inProgress = new AtomicInteger(0);

        // Отправляем задачи на выполнение
        for (int i = 0; i < 30; i++) {
            final int number = i;
            Thread.sleep(10);

            System.out.println("создание #" + number);
            executor.submit(() -> {
                int working = inProgress.incrementAndGet();
                System.out.println("начать #" + number + ", в процессе работы: " + working);
                try {
                    Thread.sleep(Math.round(1000 + Math.random() * 2000));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    working = inProgress.decrementAndGet();
                    int done = count.incrementAndGet();
                    System.out.println("закончено #" + number + ", в процессе работы: " + working + ", выполненные задачи: " + done);
                }
                return null;
            });
        }

        executor.shutdown();
        if (!executor.awaitTermination(2, TimeUnit.MINUTES)) {
            executor.shutdownNow();
        }

        System.out.println("Total: " + count.get());
    }
}