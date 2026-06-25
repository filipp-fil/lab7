package server.storage;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaInitializer {

    private final DatabaseConnectionProvider connectionProvider;

    public SchemaInitializer(DatabaseConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public void initTables() {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                login VARCHAR(50) UNIQUE NOT NULL,
                password_hash VARCHAR(32) NOT NULL,
                secret_question VARCHAR(50) NOT NULL,
                secret_answer_hash VARCHAR(32) NOT NULL
            )
        """;

        String createProductsTable = """
            CREATE TABLE IF NOT EXISTS products (
                id SERIAL PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                coord_x FLOAT NOT NULL,
                coord_y FLOAT NOT NULL,
                creation_date DATE NOT NULL,
                price INT NOT NULL CHECK (price > 0),
                manufacture_cost FLOAT NOT NULL,
                unit_of_measure VARCHAR(20),
                manufacturer_name VARCHAR(255) NOT NULL,
                manufacturer_turnover FLOAT NOT NULL,
                manufacturer_type VARCHAR(30) NOT NULL,
                street VARCHAR(255),
                location_x BIGINT,
                location_y FLOAT,
                location_z FLOAT,
                location_name VARCHAR(255),
                user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE
            )
        """;

        try (Connection conn = connectionProvider.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createProductsTable);
            System.out.println("Tables initialized");
        } catch (SQLException e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }
}