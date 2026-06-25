package server.storage;

import common.model.Product;
import java.sql.SQLException;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListSet;

public class DatabaseManager {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductCache cache;

    public DatabaseManager(String dbUrl, String dbUser, String dbPassword) {
        DatabaseConnectionProvider connectionProvider =
                new DatabaseConnectionProvider(dbUrl, dbUser, dbPassword);

        SchemaInitializer schemaInitializer =
                new SchemaInitializer(connectionProvider);

        this.cache = new ProductCache();

        ProductMapper mapper = new ProductMapper();

        this.userRepository = new UserRepository(connectionProvider);

        this.productRepository = new ProductRepository(
                connectionProvider, mapper, cache
        );

        schemaInitializer.initTables();
        productRepository.loadIntoCache();
    }

    public Optional<Integer> authenticate(String login, String password) {
        return userRepository.authenticate(login, password);
    }

    public boolean registerUser(String login, String password, String secretQuestion, String secretAnswer) {
        return userRepository.register(login, password, secretQuestion, secretAnswer);
    }

    public boolean resetPassword(String login, String secretQuestion, String secretAnswer, String newPassword) {
        return userRepository.resetPassword(login, secretQuestion, secretAnswer, newPassword);
    }

    public String getSecretQuestion(String login) {
        return userRepository.getSecretQuestion(login);
    }

    public boolean userExists(String login) {
        return userRepository.userExists(login);
    }

    public long addProduct(Product product, int userId) throws SQLException {
        return productRepository.add(product, userId);
    }

    public boolean removeProduct(long id, int userId) {
        return productRepository.remove(id, userId);
    }

    public boolean updateProduct(long id, Product newData, int userId) {
        return productRepository.update(id, newData, userId);
    }

    public void clearUserProducts(int userId) {
        productRepository.clearByUser(userId);
    }

    public boolean productBelongsToUser(long productId, int userId) {
        return productRepository.belongsToUser(productId, userId);
    }

    public ConcurrentSkipListSet<Product> getCachedCollection() {
        return cache.getAll();
    }
}