package server.storage;

import common.model.*;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ProductMapper {

    public Product map(ResultSet rs) throws SQLException {
        Coordinates coordinates = new Coordinates(
                rs.getFloat("coord_x"),
                rs.getDouble("coord_y")
        );

        long locX = rs.getLong("location_x");
        if (rs.wasNull()) locX = 0L;

        double locY = rs.getDouble("location_y");
        if (rs.wasNull()) locY = 0.0;

        double locZ = rs.getDouble("location_z");
        if (rs.wasNull()) locZ = 0.0;

        String locName = rs.getString("location_name");
        if (locName == null) locName = "Unknown";

        Location location = new Location(locX, locY, locZ, locName);
        Address address = new Address(rs.getString("street"), location);

        Organization manufacturer = new Organization(
                0,
                rs.getString("manufacturer_name"),
                rs.getFloat("manufacturer_turnover"),
                OrganizationType.valueOf(rs.getString("manufacturer_type")),
                address
        );

        String uomStr = rs.getString("unit_of_measure");
        UnitOfMeasure uom = null;
        if (uomStr != null && !uomStr.isEmpty()) {
            try {
                uom = UnitOfMeasure.valueOf(uomStr);
            } catch (IllegalArgumentException e) {
                System.err.println("Unknown UOM: " + uomStr);
            }
        }

        return new Product(
                rs.getLong("id"),
                rs.getString("name"),
                coordinates,
                rs.getDate("creation_date").toLocalDate(),
                rs.getInt("price"),
                rs.getFloat("manufacture_cost"),
                uom,
                manufacturer
        );
    }
}