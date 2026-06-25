package common.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Locale;

public class Product implements Comparable<Product>, Serializable {
    private static final long serialVersionUID = 1L;
    private long id;
    private String name;
    private Coordinates coordinates;
    private final LocalDate creationDate;
    private Integer price;
    private Float manufactureCost;
    private UnitOfMeasure unitOfMeasure;
    private Organization manufacturer;

    public Product(long id, String name, Coordinates coordinates, LocalDate creationDate,
                   Integer price, Float manufactureCost, UnitOfMeasure unitOfMeasure, Organization manufacturer) {
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = creationDate;
        this.price = price;
        this.manufactureCost = manufactureCost;
        this.unitOfMeasure = unitOfMeasure;
        this.manufacturer = manufacturer;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public Coordinates getCoordinates() { return coordinates; }
    public LocalDate getCreationDate() { return creationDate; }
    public Integer getPrice() { return price; }
    public Float getManufactureCost() { return manufactureCost; }
    public UnitOfMeasure getUnitOfMeasure() { return unitOfMeasure; }
    public Organization getManufacturer() { return manufacturer; }
    public void setId(long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCoordinates(Coordinates coordinates) { this.coordinates = coordinates; }
    public void setPrice(Integer price) { this.price = price; }
    public void setManufactureCost(Float manufactureCost) { this.manufactureCost = manufactureCost; }
    public void setUnitOfMeasure(UnitOfMeasure unitOfMeasure) { this.unitOfMeasure = unitOfMeasure; }
    public void setManufacturer(Organization manufacturer) { this.manufacturer = manufacturer; }

    @Override
    public int compareTo(Product other) {
        return Float.compare(this.manufactureCost, other.manufactureCost);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "Product{id=%d, name='%s', price=%d, cost=%.2f, uom=%s, manufacturer=%s}",
                id, name, price, manufactureCost, unitOfMeasure, manufacturer != null ? manufacturer.getName() : "null");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Product) o).id;
    }

    @Override
    public int hashCode() { return Long.hashCode(id); }
}