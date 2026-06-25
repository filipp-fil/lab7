package server.parser;

import common.model.*;
import java.time.LocalDate;

public class ProductParser {
    public static Product parseFromString(String input) throws ParseException {
        try {
            String content = input.trim();
            if (content.startsWith("{") && content.endsWith("}")) {
                content = content.substring(1, content.length() - 1);
            }
            String name = null;
            Integer price = null;
            Float cost = null;
            UnitOfMeasure uom = null;
            String manufacturerName = null;
            Float manufacturerTurnover = null;
            OrganizationType manufacturerType = null;
            String street = null;
            Long locationX = null;
            Double locationY = null;
            Double locationZ = null;
            String locationName = null;
            String[] pairs = content.split(",(?=(?:[^']*'[^']*')*[^']*$)");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                if (kv.length < 2) continue;
                String key = kv[0].trim().toLowerCase();
                String value = kv[1].trim();
                if (value.startsWith("'") && value.endsWith("'")) {
                    value = value.substring(1, value.length() - 1);
                }
                switch (key) {
                    case "name": name = value; break;
                    case "price": price = Integer.parseInt(value); break;
                    case "cost": cost = Float.parseFloat(value); break;
                    case "uom":
                        if (!value.isEmpty() && !"null".equals(value)) {
                            uom = UnitOfMeasure.valueOf(value.toUpperCase());
                        }
                        break;
                    case "manufacturer": manufacturerName = value; break;
                    case "manufacturer_turnover": manufacturerTurnover = Float.parseFloat(value); break;
                    case "manufacturer_type": manufacturerType = OrganizationType.valueOf(value.toUpperCase()); break;
                    case "street": street = value; break;
                    case "location_x": locationX = Long.parseLong(value); break;
                    case "location_y": locationY = Double.parseDouble(value); break;
                    case "location_z": locationZ = Double.parseDouble(value); break;
                    case "location_name": locationName = value; break;
                }
            }
            if (name == null || price == null || cost == null || manufacturerName == null) {
                throw new ParseException("Required fields: name, price, cost, manufacturer");
            }
            Coordinates coordinates = new Coordinates(0.0f, 0.0);
            if (manufacturerTurnover == null) manufacturerTurnover = 1.0f;
            if (manufacturerType == null) manufacturerType = OrganizationType.COMMERCIAL;
            if (street == null) street = "Default Street";
            if (locationX == null) locationX = 0L;
            if (locationY == null) locationY = 0.0;
            if (locationZ == null) locationZ = 0.0;
            if (locationName == null) locationName = "Default City";
            Location location = new Location(locationX, locationY, locationZ, locationName);
            Address address = new Address(street, location);
            Organization manufacturer = new Organization(0, manufacturerName, manufacturerTurnover, manufacturerType, address);
            return new Product(0, name, coordinates, LocalDate.now(), price, cost, uom, manufacturer);
        } catch (Exception e) {
            throw new ParseException("Parse error: " + e.getMessage());
        }
    }

    public static class ParseException extends Exception {
        public ParseException(String message) {
            super(message);
        }
    }
}