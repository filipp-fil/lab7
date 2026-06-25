package server.storage;

import common.model.Product;

import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ProductCache {

    private final ConcurrentSkipListSet<Product> data = new ConcurrentSkipListSet<>();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public void add(Product product) {
        lock.writeLock().lock();
        try {
            data.add(product);
            System.out.println("Product added to cache: ID=" + product.getId());
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void remove(long id) {
        lock.writeLock().lock();
        try {
            data.removeIf(p -> p.getId() == id);
            System.out.println("Product removed from cache: ID=" + id);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void update(long id, Product newData) {
        lock.writeLock().lock();
        try {
            data.removeIf(p -> p.getId() == id);
            newData.setId(id);
            data.add(newData);
            System.out.println("Product updated in cache: ID=" + id);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void reload(ConcurrentSkipListSet<Product> newData) {
        lock.writeLock().lock();
        try {
            data.clear();
            data.addAll(newData);
            System.out.println("Cache reloaded: " + data.size() + " products");
        } finally {
            lock.writeLock().unlock();
        }
    }

    public ConcurrentSkipListSet<Product> getAll() {
        lock.readLock().lock();
        try {
            return new ConcurrentSkipListSet<>(data);
        } finally {
            lock.readLock().unlock();
        }
    }
}