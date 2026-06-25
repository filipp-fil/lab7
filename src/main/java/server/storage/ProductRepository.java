package server.storage;

import common.model.*;

import java.sql.*;
import java.util.concurrent.ConcurrentSkipListSet;

public class ProductRepository {

    private final DatabaseConnectionProvider connectionProvider;
    private final ProductMapper mapper;
    private final ProductCache cache;

    public ProductRepository(DatabaseConnectionProvider connectionProvider,
                             ProductMapper mapper,
                             ProductCache cache) {
        this.connectionProvider = connectionProvider;
        this.mapper = mapper;
        this.cache = cache;
    }

    public void loadIntoCache() {
        String query = "SELECT * FROM products";
        ConcurrentSkipListSet<Product> loaded = new ConcurrentSkipListSet<>();

        try (Connection conn = connectionProvider.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Product product = mapper.map(rs);
                loaded.add(product);
                System.out.println("Loaded product: ID=" + product.getId()
                        + ", Name=" + product.getName());
            }
            cache.reload(loaded);

        } catch (SQLException e) {
            System.err.println("Cache load error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public long add(Product product, int userId) throws SQLException {
        String query = """
            INSERT INTO products
            (name, coord_x, coord_y, creation_date, price, manufacture_cost,
             unit_of_measure, manufacturer_name, manufacturer_turnover, manufacturer_type,
             street, location_x, location_y, location_z, location_name, user_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            RETURNING id
        """;

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            fillProductStatement(pstmt, product, userId);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                long newId = rs.getLong(1);
                product.setId(newId);
                cache.add(product);
                return newId;
            }
        }
        throw new SQLException("Failed to add product");
    }

    public boolean remove(long id, int userId) {
        String query = "DELETE FROM products WHERE id = ? AND user_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, id);
            pstmt.setInt(2, userId);
            int affected = pstmt.executeUpdate();

            if (affected > 0) {
                cache.remove(id);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Remove error: " + e.getMessage());
        }
        return false;
    }

    public boolean update(long id, Product newData, int userId) {
        String query = """
            UPDATE products SET
                name = ?, coord_x = ?, coord_y = ?, creation_date = ?,
                price = ?, manufacture_cost = ?, unit_of_measure = ?,
                manufacturer_name = ?, manufacturer_turnover = ?, manufacturer_type = ?,
                street = ?, location_x = ?, location_y = ?, location_z = ?, location_name = ?
            WHERE id = ? AND user_id = ?
        """;

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            fillUpdateStatement(pstmt, newData, id, userId);

            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                cache.update(id, newData);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Update error: " + e.getMessage());
        }
        return false;
    }

    public void clearByUser(int userId) {
        String query = "DELETE FROM products WHERE user_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            int deleted = pstmt.executeUpdate();

            loadIntoCache();

            System.out.println("Cleared " + deleted + " products for user " + userId);

        } catch (SQLException e) {
            System.err.println("Clear error: " + e.getMessage());
        }
    }

    public boolean belongsToUser(long productId, int userId) {
        String query = "SELECT id FROM products WHERE id = ? AND user_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setLong(1, productId);
            pstmt.setInt(2, userId);
            return pstmt.executeQuery().next();
        } catch (SQLException e) {
            System.err.println("Check ownership error: " + e.getMessage());
            return false;
        }
    }


    private void fillProductStatement(PreparedStatement pstmt,
                                      Product product,
                                      int userId) throws SQLException {
        pstmt.setString(1, product.getName());
        pstmt.setFloat(2, product.getCoordinates().getX());
        pstmt.setDouble(3, product.getCoordinates().getY());
        pstmt.setDate(4, Date.valueOf(product.getCreationDate()));
        pstmt.setInt(5, product.getPrice());
        pstmt.setFloat(6, product.getManufactureCost());
        pstmt.setString(7, product.getUnitOfMeasure() != null
                ? product.getUnitOfMeasure().name() : null);
        pstmt.setString(8, product.getManufacturer().getName());
        pstmt.setFloat(9, product.getManufacturer().getAnnualTurnover());
        pstmt.setString(10, product.getManufacturer().getType().name());
        fillAddressAndLocation(pstmt, product, 11);
        pstmt.setInt(16, userId);
    }

    private void fillUpdateStatement(PreparedStatement pstmt,
                                     Product newData,
                                     long id,
                                     int userId) throws SQLException {
        pstmt.setString(1, newData.getName());
        pstmt.setFloat(2, newData.getCoordinates().getX());
        pstmt.setDouble(3, newData.getCoordinates().getY());
        pstmt.setDate(4, Date.valueOf(newData.getCreationDate()));
        pstmt.setInt(5, newData.getPrice());
        pstmt.setFloat(6, newData.getManufactureCost());
        pstmt.setString(7, newData.getUnitOfMeasure() != null
                ? newData.getUnitOfMeasure().name() : null);
        pstmt.setString(8, newData.getManufacturer().getName());
        pstmt.setFloat(9, newData.getManufacturer().getAnnualTurnover());
        pstmt.setString(10, newData.getManufacturer().getType().name());
        fillAddressAndLocation(pstmt, newData, 11);
        pstmt.setLong(16, id);
        pstmt.setInt(17, userId);
    }

    private void fillAddressAndLocation(PreparedStatement pstmt,
                                        Product product,
                                        int startIndex) throws SQLException {
        Address addr = product.getManufacturer().getPostalAddress();
        pstmt.setString(startIndex, addr != null ? addr.getStreet() : null);

        Location loc = addr != null ? addr.getTown() : null;
        pstmt.setLong(startIndex + 1, loc != null && loc.getX() != null ? loc.getX() : 0L);
        pstmt.setDouble(startIndex + 2, loc != null && loc.getY() != null ? loc.getY() : 0.0);
        pstmt.setDouble(startIndex + 3, loc != null && loc.getZ() != null ? loc.getZ() : 0.0);
        pstmt.setString(startIndex + 4, loc != null ? loc.getName() : null);
    }
}