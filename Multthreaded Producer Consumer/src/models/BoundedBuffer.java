package models;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class BoundedBuffer<T> {
    private final Queue<T> queue;
    private final Integer capacity;

    // tells thread to obtain lock in a fifo manner and not just barge in to acquire locks
    private final ReentrantLock lock = new ReentrantLock(true);


    // Both conditions are bound to a single lock and it should release the lock while waiting and
    // acquire the same lock when awakened
    // Create a new condition used by producer to wait until queue is full
    private final Condition notFull = lock.newCondition();

    // Create a new condition used by consumer to wait until queue is empty
    private final Condition notEmpty = lock.newCondition();


    public BoundedBuffer(int capacity){
        this.queue = new LinkedList<>();
        this.capacity = capacity;
    }

    public void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while(queue.size() == capacity){
                // since queue is full, producer will wait
                System.out.println("Queue is Full");
                notFull.await();
            }
            queue.add(item);
            System.out.println("Item put " + item.toString());
            notEmpty.signal(); // wake consumer
        } finally {
            lock.unlock();
        }
    }

    public T take() throws InterruptedException {
        lock.lock();
        try {
            while(queue.isEmpty()){
                System.out.println("Queue is Empty");
                notEmpty.await();
            }
            T item = queue.poll();
            System.out.println("Item taken " + item.toString());
            notFull.signal();
            return item;
        } finally {
            lock.unlock();
        }
    }

}
