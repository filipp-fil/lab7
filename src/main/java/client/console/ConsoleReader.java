package client.console;

import common.model.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class ConsoleReader {
    private final BufferedReader reader;

    public ConsoleReader() {
        this.reader = new BufferedReader(new InputStreamReader(System.in));
    }

    public Product readProduct() {
        try {
            System.out.println("\n=== Create New Product ===");
            String name = readName();
            Coordinates coords = readCoordinates();
            Integer price = readPrice();
            Float cost = readCost();
            UnitOfMeasure uom = readUnitOfMeasure();
            Organization org = readOrganization();
            return new Product(0, name, coords, java.time.LocalDate.now(), price, cost, uom, org);
        } catch (IOException e) {
            throw new RuntimeException("Input error", e);
        }
    }

    private String readName() throws IOException {
        while (true) {
            System.out.print("Product name: ");
            String name = reader.readLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("Name cannot be empty!");
        }
    }

    private Coordinates readCoordinates() throws IOException {
        System.out.println("Coordinates:");
        float x;
        while (true) {
            System.out.print("  X: ");
            try {
                x = Float.parseFloat(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Enter a number!");
            }
        }
        double y;
        while (true) {
            System.out.print("  Y: ");
            try {
                y = Double.parseDouble(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Enter a number!");
            }
        }
        return new Coordinates(x, y);
    }

    private Integer readPrice() throws IOException {
        while (true) {
            System.out.print("Price (>0): ");
            try {
                int price = Integer.parseInt(reader.readLine());
                if (price > 0) return price;
                System.out.println("Price must be > 0!");
            } catch (NumberFormatException e) {
                System.out.println("Enter an integer!");
            }
        }
    }

    private Float readCost() throws IOException {
        while (true) {
            System.out.print("Manufacture cost: ");
            try {
                return Float.parseFloat(reader.readLine());
            } catch (NumberFormatException e) {
                System.out.println("Enter a number!");
            }
        }
    }

    private UnitOfMeasure readUnitOfMeasure() throws IOException {
        while (true) {
            System.out.print("Unit of measure (KILOGRAMS, METERS, LITERS, MILLILITERS, or empty): ");
            String uomStr = reader.readLine().trim();
            if (uomStr.isEmpty()) return null;
            try {
                return UnitOfMeasure.valueOf(uomStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid unit! Available: KILOGRAMS, METERS, LITERS, MILLILITERS");
            }
        }
    }

    private Organization readOrganization() throws IOException {
        System.out.println("Manufacturer:");
        String name = readOrgName();
        Float turnover = readTurnover();
        OrganizationType type = readOrgType();
        Address address = readAddress();
        return new Organization(0, name, turnover, type, address);
    }

    private String readOrgName() throws IOException {
        while (true) {
            System.out.print("  Organization name: ");
            String name = reader.readLine().trim();
            if (!name.isEmpty()) return name;
            System.out.println("Name cannot be empty!");
        }
    }

    private Float readTurnover() throws IOException {
        while (true) {
            System.out.print("  Annual turnover (>0): ");
            try {
                float turnover = Float.parseFloat(reader.readLine());
                if (turnover > 0) return turnover;
                System.out.println("Turnover must be > 0!");
            } catch (NumberFormatException e) {
                System.out.println("Enter a number!");
            }
        }
    }

    private OrganizationType readOrgType() throws IOException {
        while (true) {
            System.out.print("  Type (COMMERCIAL, PUBLIC, GOVERNMENT, TRUST, PRIVATE_LIMITED_COMPANY): ");
            String typeStr = reader.readLine().trim().toUpperCase();
            try {
                return OrganizationType.valueOf(typeStr);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid type!");
            }
        }
    }

    private Address readAddress() throws IOException {
        System.out.print("  Street: ");
        String street = reader.readLine().trim();
        System.out.println("  Location:");
        long x;
        while (true) {
            System.out.print("    X: ");
            try {
                x = Long.parseLong(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Enter an integer!");
            }
        }
        double y;
        while (true) {
            System.out.print("    Y: ");
            try {
                y = Double.parseDouble(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Enter a number!");
            }
        }
        double z;
        while (true) {
            System.out.print("    Z: ");
            try {
                z = Double.parseDouble(reader.readLine());
                break;
            } catch (NumberFormatException e) {
                System.out.println("Enter a number!");
            }
        }
        System.out.print("    Name: ");
        String name = reader.readLine();
        Location location = new Location(x, y, z, name);
        return new Address(street, location);
    }

    public String readLine() {
        try {
            return reader.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return readLine();
    }

    public void close() {
        try {
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}