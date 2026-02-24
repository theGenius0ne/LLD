import models.BoundedBuffer;
import models.Consumer;
import models.Producer;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ProducerConsumer {
    private static int PRODUCER_COUNT = 3;
    private static int CONSUMER_COUNT = 2;
    public static void main(String[] args) throws InterruptedException {
        BoundedBuffer<Integer> buffer = new BoundedBuffer<>(5);
        ExecutorService producerPool = Executors.newFixedThreadPool(PRODUCER_COUNT);
        ExecutorService consumerPool = Executors.newFixedThreadPool(CONSUMER_COUNT);

        for(int i = 1; i <= PRODUCER_COUNT; i++){
            producerPool.submit(new Producer(buffer, i));
        }

        for(int i = 1; i <= CONSUMER_COUNT; i++){
            consumerPool.submit(new Consumer(buffer, i));
        }

        /**
         * What shutdown() does
         * Stops accepting new tasks
         * Allows submitted producers to finish
         */
        producerPool.shutdown();

        /**
         * What awaitTermination() does
         * Main thread waits up to 5 seconds
         * Ensures producers complete
         */
        producerPool.awaitTermination(10, TimeUnit.SECONDS);

        for(int i = 1; i <= CONSUMER_COUNT; i++){
            buffer.put(Consumer.POISON_PILL);
        }

        consumerPool.shutdown();
        consumerPool.awaitTermination(5, TimeUnit.SECONDS);

        //shutdown() allows already submitted tasks to complete,
        // whereas shutdownNow() attempts to stop all actively executing tasks immediately by interrupting them.
        // Using shutDown now as while(true) has been used
//        consumerPool.shutdownNow();
    }
}