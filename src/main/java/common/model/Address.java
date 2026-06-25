package common.model;

import java.io.Serializable;

public class Address implements Serializable {
    private static final long serialVersionUID = 1L;
    private String street;
    private Location town;

    public Address(String street, Location town) {
        this.street = street;
        this.town = town;
    }

    public String getStreet() { return street; }
    public Location getTown() { return town; }
    public void setStreet(String street) { this.street = street; }
    public void setTown(Location town) { this.town = town; }

    @Override
    public String toString() {
        return String.format("Address{street='%s', town=%s}", street, town);
    }
}