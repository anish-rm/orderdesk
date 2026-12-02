package com.orderdesk.util;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public final class BoundedBuffer<T> {
    private final Object[] elements;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();
    private final int capacity;
    private int head = 0;
    private int tail = 0;
    private int size = 0;

    public BoundedBuffer(int capacity) {
        if(capacity <= 0) throw new IllegalArgumentException("capacity must be positive: " + capacity);
        this.capacity = capacity;
        elements = new Object[capacity];
    }

    public void put(T item) throws InterruptedException {
        if(item == null) throw new IllegalArgumentException("item is required");
        lock.lock();
        try{
            while(size == capacity){
                notFull.await();
            }
            elements[head] = item;
            head++;
            size++;
            if(head == capacity) head = 0;
            notEmpty.signal();
        }
        finally {
            lock.unlock();
        }
    }
    
    @SuppressWarnings("unchecked")
    public T take() throws InterruptedException {
        lock.lock();
        try{
            while(size == 0){
                notEmpty.await();
            }
            T res = (T)elements[tail];
            tail++;
            size--;
            if(tail == capacity) tail = 0;
            notFull.signal();
            return res;
        }
        finally {
            lock.unlock();
        }
    }

    public int size() {
        lock.lock();
        try{
            return size;
        }
        finally {
            lock.unlock();
        }
    }
}