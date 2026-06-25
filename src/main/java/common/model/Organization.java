package common.model;

import java.io.Serializable;

public class Organization implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String name;
    private Float annualTurnover;
    private OrganizationType type;
    private Address postalAddress;

    public Organization(int id, String name, Float annualTurnover, OrganizationType type, Address postalAddress) {
        this.id = id;
        this.name = name;
        this.annualTurnover = annualTurnover;
        this.type = type;
        this.postalAddress = postalAddress;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Float getAnnualTurnover() { return annualTurnover; }
    public OrganizationType getType() { return type; }
    public Address getPostalAddress() { return postalAddress; }
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAnnualTurnover(Float annualTurnover) { this.annualTurnover = annualTurnover; }
    public void setType(OrganizationType type) { this.type = type; }
    public void setPostalAddress(Address postalAddress) { this.postalAddress = postalAddress; }

    @Override
    public String toString() {
        return String.format("Organization{id=%d, name='%s'}", id, name);
    }
}