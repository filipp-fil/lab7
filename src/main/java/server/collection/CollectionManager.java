package server.collection;

import common.model.Product;
import server.storage.DatabaseManager;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Collectors;

public class CollectionManager {
    private final DatabaseManager dbManager;

    public CollectionManager(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    public ConcurrentSkipListSet<Product> getCollection() {
        return dbManager.getCachedCollection();
    }
    public Optional<Integer> authenticate(String login, String password) {
        return dbManager.authenticate(login, password);
    }

    public Optional<Product> findById(long id) {
        return getCollection().stream().filter(p -> p.getId() == id).findFirst();
    }

    public boolean add(Product product, int userId) {
        try {
            dbManager.addProduct(product, userId);
            return true;
        } catch (Exception e) {
            System.err.println("Add error: " + e.getMessage());
            return false;
        }
    }

    public boolean removeById(long id, int userId) {
        if (!dbManager.productBelongsToUser(id, userId)) {
            return false;
        }
        return dbManager.removeProduct(id, userId);
    }

    public void clear(int userId) {
        dbManager.clearUserProducts(userId);
    }

    public int size() {
        return getCollection().size();
    }

    public boolean isEmpty() {
        return getCollection().isEmpty();
    }

    public Optional<Product> findMax() {
        return getCollection().stream().max(Product::compareTo);
    }

    public Optional<Product> findMin() {
        return getCollection().stream().min(Product::compareTo);
    }

    public int removeGreater(Product threshold, int userId) {
        List<Product> toRemove = getCollection().stream()
                .filter(p -> p.compareTo(threshold) > 0)
                .filter(p -> dbManager.productBelongsToUser(p.getId(), userId))
                .collect(Collectors.toList());
        int count = 0;
        for (Product p : toRemove) {
            if (dbManager.removeProduct(p.getId(), userId)) {
                count++;
            }
        }
        return count;
    }

    public boolean addIfMax(Product product, int userId) {
        return findMax().map(max -> product.compareTo(max) > 0).orElse(true) && add(product, userId);
    }

    public boolean addIfMin(Product product, int userId) {
        return findMin().map(min -> product.compareTo(min) < 0).orElse(true) && add(product, userId);
    }

    public List<Product> filterByManufacturer(String name) {
        return getCollection().stream()
                .filter(p -> p.getManufacturer().getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Product> getDescending() {
        return getCollection().stream()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
    }

    public Set<Float> getUniqueCosts() {
        return getCollection().stream()
                .map(Product::getManufactureCost)
                .collect(Collectors.toSet());
    }

    public boolean updateProduct(long id, Product newData, int userId) {
        if (!dbManager.productBelongsToUser(id, userId)) {
            return false;
        }
        return dbManager.updateProduct(id, newData, userId);
    }
}