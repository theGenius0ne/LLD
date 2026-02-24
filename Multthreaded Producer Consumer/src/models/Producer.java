package models;

public class Producer implements Runnable{

    private final BoundedBuffer buffer;
    private final Integer producerId;

    public Producer(BoundedBuffer<Integer> buffer, Integer producerId){
        this.buffer = buffer;
        this.producerId = producerId;
    }

    @Override
    public void run() {
        try {
            for(int i = 0; i < 5; i++){
                int item = producerId * 100 + i;
                buffer.put(item);
//                System.out.println("Producer " + producerId + " produced " + item);
                Thread.sleep(100);
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
        }
    }
}
