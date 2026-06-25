package server;

import server.collection.CollectionManager;
import server.registry.ServerRegistryInitializer;
import server.config.ConfigLoader;
import common.registry.CommandRegistry;
import server.network.ServerChannel;
import server.storage.DatabaseManager;

public class ServerApp {
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        System.out.println("=== SERVER STARTED ===");
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL driver loaded");
        } catch (ClassNotFoundException e) {
            System.err.println("PostgreSQL driver not found: " + e.getMessage());
            System.exit(1);
        }
        String dbUrl = ConfigLoader.getDbUrl();
        String dbUser = ConfigLoader.getDbUser();
        String dbPassword = ConfigLoader.getDbPassword();
        System.out.println("Connecting to: " + dbUrl);
        DatabaseManager dbManager = new DatabaseManager(dbUrl, dbUser, dbPassword);
        CollectionManager collectionManager = new CollectionManager(dbManager);
        CommandRegistry registry = ServerRegistryInitializer.initialize(collectionManager, dbManager);
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        ServerChannel server = new ServerChannel(port, registry, dbManager);
        try {
            server.start();
        } catch (Exception e) {
            System.err.println("Server error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}