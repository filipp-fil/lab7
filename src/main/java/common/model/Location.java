package common.model;

import java.io.Serializable;
import java.util.Locale;

public class Location implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long x;
    private Double y;
    private Double z;
    private String name;

    public Location(Long x, Double y, Double z, String name) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.name = name;
    }

    public Long getX() { return x; }
    public Double getY() { return y; }
    public Double getZ() { return z; }
    public String getName() { return name; }
    public void setX(Long x) { this.x = x; }
    public void setY(Double y) { this.y = y; }
    public void setZ(Double z) { this.z = z; }
    public void setName(String name) { this.name = name; }

    @Override
    public String toString() {
        return String.format(Locale.US, "Location{x=%d, y=%f, z=%f, name='%s'}", x, y, z, name);
    }
}