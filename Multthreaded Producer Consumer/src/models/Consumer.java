package models;

public class Consumer implements Runnable{
    private final BoundedBuffer buffer;
    private final Integer consumerId;
    public final static int POISON_PILL = -1;

    public Consumer(BoundedBuffer<Integer> buffer, Integer consumerId){
        this.buffer = buffer;
        this.consumerId = consumerId;
    }

    @Override
    public void run() {
        try {
            while(true) {
                Integer item = (Integer) buffer.take();
                if (item == POISON_PILL) {
                    System.out.println("Consumer exiting");
                    break;
                }
//                System.out.println("Consumer " + consumerId + " consumed " + item);
                Thread.sleep(200);
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }
    }
}
